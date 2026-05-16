package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.BusinessException;
import com.library.common.Constants;
import com.library.dto.AbnormalReturnRequest;
import com.library.dto.BorrowRequest;
import com.library.entity.*;
import com.library.mapper.*;
import com.library.service.BorrowService;
import com.library.service.SystemRuleService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class BorrowServiceImpl implements BorrowService {

    @Autowired private BorrowRecordMapper borrowRecordMapper;
    @Autowired private BookSkuMapper bookSkuMapper;
    @Autowired private ReaderMapper readerMapper;
    @Autowired private ViolationRecordMapper violationRecordMapper;
    @Autowired private SystemRuleService systemRuleService;

    @Override
    @Transactional
    public void staffBorrow(BorrowRequest request, String operatorId) {
        doBorrow(request.getReaderId(), request.getBarcode(), operatorId);
    }

    @Override
    @Transactional
    public void selfBorrow(String barcode, String readerId) {
        doBorrow(readerId, barcode, null);
    }

    private void doBorrow(String readerId, String barcode, String operatorId) {
        // 1. 验证读者
        Reader reader = readerMapper.selectById(readerId);
        if (reader == null) {
            throw new BusinessException("读者不存在");
        }
        if (!Constants.READER_NORMAL.equals(reader.getStatus())) {
            throw new BusinessException("读者账户异常，禁止借阅");
        }
        if (reader.getCurrentBorrowed() >= reader.getRemainingQuota()) {
            throw new BusinessException("已达最大借阅数量");
        }

        // 2. 验证图书
        BookSku sku = bookSkuMapper.selectById(barcode);
        if (sku == null) {
            throw new BusinessException("图书不存在");
        }
        if (!Constants.SKU_AVAILABLE.equals(sku.getStatus())) {
            throw new BusinessException("图书不可借阅，当前状态: " + sku.getStatus());
        }

        // 3. 获取借阅天数
        String daysStr = systemRuleService.getRuleValue(Constants.RULE_MAX_BORROW_DAYS);
        int maxDays = daysStr != null ? Integer.parseInt(daysStr) : 30;

        // 4. 生成借阅记录
        BorrowRecord record = new BorrowRecord();
        record.setReaderId(readerId);
        record.setBarcode(barcode);
        record.setIsbn(sku.getIsbn());
        record.setOperatorId(operatorId);
        record.setBorrowTime(LocalDateTime.now());
        record.setBorrowLocation("图书馆");
        record.setDueDate(LocalDate.now().plusDays(maxDays));
        record.setRenewCount(0);
        record.setStatus(Constants.BORROW_BORROWED);
        borrowRecordMapper.insert(record);

        // 5. 更新图书状态
        sku.setStatus(Constants.SKU_BORROWED);
        sku.setBorrowCount(sku.getBorrowCount() + 1);
        bookSkuMapper.updateById(sku);

        // 6. 更新读者数据
        reader.setCurrentBorrowed(reader.getCurrentBorrowed() + 1);
        reader.setTotalBorrowed(reader.getTotalBorrowed() + 1);
        readerMapper.updateById(reader);
    }

    @Override
    @Transactional
    public void staffReturn(String barcode, String operatorId) {
        doReturn(barcode, null, null, operatorId);
    }

    @Override
    @Transactional
    public void abnormalReturn(AbnormalReturnRequest request, String operatorId) {
        doReturn(request.getBarcode(), request.getType(), request.getDetail(), operatorId);
    }

    private void doReturn(String barcode, String abnormalType, String abnormalDetail, String operatorId) {
        // 1. 查找借阅记录
        BorrowRecord record = borrowRecordMapper.selectOne(
            new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getBarcode, barcode)
                .eq(BorrowRecord::getStatus, Constants.BORROW_BORROWED));

        if (record == null) {
            throw new BusinessException("该图书未借出，无需归还");
        }

        // 2. 更新借阅记录
        record.setStatus(Constants.BORROW_RETURNED);
        record.setReturnDate(LocalDateTime.now());
        borrowRecordMapper.updateById(record);

        // 3. 更新图书状态
        BookSku sku = bookSkuMapper.selectById(barcode);
        if (abnormalType != null) {
            if ("LOST".equals(abnormalType)) {
                sku.setStatus(Constants.SKU_LOST_COMPENSATED);
            } else if ("DAMAGED".equals(abnormalType)) {
                sku.setStatus(Constants.SKU_DAMAGED_PENDING);
            } else {
                sku.setStatus(Constants.SKU_AVAILABLE);
            }
        } else {
            sku.setStatus(Constants.SKU_AVAILABLE);
        }
        bookSkuMapper.updateById(sku);

        // 4. 更新读者数据
        Reader reader = readerMapper.selectById(record.getReaderId());
        reader.setCurrentBorrowed(Math.max(0, reader.getCurrentBorrowed() - 1));
        readerMapper.updateById(reader);

        // 5. 逾期检测与罚款
        if (abnormalType != null) {
            BigDecimal fine = BigDecimal.ZERO;
            if ("LOST".equals(abnormalType)) {
                fine = sku.getPurchasePrice();
            } else if ("DAMAGED".equals(abnormalType)) {
                fine = sku.getPurchasePrice().multiply(new BigDecimal("0.5"));
            }
            createViolation(record.getReaderId(), record.getBorrowId(), abnormalType, abnormalDetail, fine);
        } else if (LocalDate.now().isAfter(record.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), LocalDate.now());
            String fineStr = systemRuleService.getRuleValue(Constants.RULE_OVERDUE_FINE_PER_DAY);
            BigDecimal finePerDay = fineStr != null ? new BigDecimal(fineStr) : new BigDecimal("0.50");
            BigDecimal fine = finePerDay.multiply(new BigDecimal(overdueDays));
            createViolation(record.getReaderId(), record.getBorrowId(), "OVERDUE", "逾期" + overdueDays + "天", fine);
        }
    }

    private void createViolation(String readerId, Long borrowId, String type, String detail, BigDecimal fineAmount) {
        ViolationRecord violation = new ViolationRecord();
        violation.setReaderId(readerId);
        violation.setBorrowId(borrowId);
        violation.setType(type);
        violation.setDetail(detail);
        violation.setStatus("PENDING");
        violation.setFineAmount(fineAmount);
        violation.setPaidAmount(BigDecimal.ZERO);
        violationRecordMapper.insert(violation);
    }

    @Override
    @Transactional
    public void selfReturn(String barcode, String readerId) {
        BorrowRecord record = borrowRecordMapper.selectOne(
            new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getBarcode, barcode)
                .eq(BorrowRecord::getReaderId, readerId)
                .eq(BorrowRecord::getStatus, Constants.BORROW_BORROWED));

        if (record == null) {
            throw new BusinessException("未找到该图书的借阅记录");
        }
        doReturn(barcode, null, null, null);
    }

    @Override
    public IPage<BorrowRecord> listRecords(Integer page, Integer size, String readerId, String bookTitle, String status) {
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(readerId)) {
            wrapper.eq(BorrowRecord::getReaderId, readerId);
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq(BorrowRecord::getStatus, status);
        }
        // bookTitle需要通过isbn关联book_spu查询，这里简化处理
        wrapper.orderByDesc(BorrowRecord::getCreateTime);
        return borrowRecordMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<BorrowRecord> myRecords(Integer page, Integer size, String readerId) {
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getReaderId, readerId)
                .orderByDesc(BorrowRecord::getCreateTime);
        return borrowRecordMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<ViolationRecord> listViolations(Integer page, Integer size, String readerId) {
        LambdaQueryWrapper<ViolationRecord> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(readerId)) {
            wrapper.eq(ViolationRecord::getReaderId, readerId);
        }
        wrapper.orderByDesc(ViolationRecord::getCreateTime);
        return violationRecordMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    @Transactional
    public void renew(Long borrowId, String readerId) {
        BorrowRecord record = borrowRecordMapper.selectById(borrowId);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }
        if (!record.getReaderId().equals(readerId)) {
            throw new BusinessException("无权操作此记录");
        }
        if (!Constants.BORROW_BORROWED.equals(record.getStatus())) {
            throw new BusinessException("该记录已归还，无法续借");
        }

        String maxRenewStr = systemRuleService.getRuleValue(Constants.RULE_MAX_RENEW_COUNT);
        int maxRenew = maxRenewStr != null ? Integer.parseInt(maxRenewStr) : 2;
        if (record.getRenewCount() >= maxRenew) {
            throw new BusinessException("已达续借次数上限");
        }

        String daysStr = systemRuleService.getRuleValue(Constants.RULE_MAX_BORROW_DAYS);
        int extendDays = daysStr != null ? Integer.parseInt(daysStr) : 30;

        record.setDueDate(record.getDueDate().plusDays(extendDays));
        record.setRenewCount(record.getRenewCount() + 1);
        borrowRecordMapper.updateById(record);
    }
}
