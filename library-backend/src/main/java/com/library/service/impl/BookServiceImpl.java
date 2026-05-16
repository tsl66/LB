package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.common.BusinessException;
import com.library.common.Constants;
import com.library.entity.BookSku;
import com.library.entity.BookSpu;
import com.library.mapper.BookSkuMapper;
import com.library.mapper.BookSpuMapper;
import com.library.service.BookService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookServiceImpl extends ServiceImpl<BookSpuMapper, BookSpu> implements BookService {

    @Autowired
    private BookSkuMapper bookSkuMapper;

    @Override
    public IPage<BookSpu> listSpuPage(Integer page, Integer size, String title, String author, Integer categoryId) {
        LambdaQueryWrapper<BookSpu> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(title)) {
            wrapper.like(BookSpu::getTitle, title);
        }
        if (StringUtils.isNotBlank(author)) {
            wrapper.like(BookSpu::getAuthor, author);
        }
        if (categoryId != null) {
            wrapper.eq(BookSpu::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(BookSpu::getCreateTime);
        return baseMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<BookSku> listSkuPage(Integer page, Integer size, String isbn, String status) {
        LambdaQueryWrapper<BookSku> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(isbn)) {
            wrapper.eq(BookSku::getIsbn, isbn);
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq(BookSku::getStatus, status);
        }
        wrapper.orderByDesc(BookSku::getCreateTime);
        return bookSkuMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void addSku(BookSku sku) {
        if (bookSkuMapper.selectById(sku.getBarcode()) != null) {
            throw new BusinessException("条码号已存在");
        }
        bookSkuMapper.insert(sku);
    }

    @Override
    public void updateSku(String barcode, BookSku sku) {
        BookSku existing = bookSkuMapper.selectById(barcode);
        if (existing == null) {
            throw new BusinessException("实体书不存在");
        }
        sku.setBarcode(barcode);
        bookSkuMapper.updateById(sku);
    }

    @Override
    @Transactional
    public void deleteSpu(String isbn) {
        long borrowedCount = bookSkuMapper.selectCount(
            new LambdaQueryWrapper<BookSku>()
                .eq(BookSku::getIsbn, isbn)
                .eq(BookSku::getStatus, Constants.SKU_BORROWED));
        if (borrowedCount > 0) {
            throw new BusinessException("该图书尚有未归还借阅，不可删除");
        }
        bookSkuMapper.delete(new LambdaQueryWrapper<BookSku>().eq(BookSku::getIsbn, isbn));
        baseMapper.deleteById(isbn);
    }

    @Override
    @Transactional
    public void deleteSku(String barcode) {
        BookSku sku = bookSkuMapper.selectById(barcode);
        if (sku == null) {
            throw new BusinessException("实体书不存在");
        }
        if (Constants.SKU_BORROWED.equals(sku.getStatus())) {
            throw new BusinessException("该图书正在借出中，不可删除");
        }
        bookSkuMapper.deleteById(barcode);
    }

    @Override
    public IPage<BookSpu> listAvailableBooks(Integer page, Integer size, String title) {
        // 查找有可用SKU的图书
        LambdaQueryWrapper<BookSpu> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(title)) {
            wrapper.like(BookSpu::getTitle, title);
        }
        wrapper.orderByDesc(BookSpu::getCreateTime);
        IPage<BookSpu> result = baseMapper.selectPage(new Page<>(page, size), wrapper);
        // 填充可用数量信息（通过summary字段临时存储）
        for (BookSpu spu : result.getRecords()) {
            long available = bookSkuMapper.selectCount(
                new LambdaQueryWrapper<BookSku>()
                    .eq(BookSku::getIsbn, spu.getIsbn())
                    .eq(BookSku::getStatus, Constants.SKU_AVAILABLE));
            long total = bookSkuMapper.selectCount(
                new LambdaQueryWrapper<BookSku>().eq(BookSku::getIsbn, spu.getIsbn()));
            spu.setSummary("可借: " + available + "/" + total + " | " + (spu.getSummary() != null ? spu.getSummary() : ""));
        }
        return result;
    }
}
