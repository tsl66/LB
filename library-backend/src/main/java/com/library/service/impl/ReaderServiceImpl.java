package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.common.BusinessException;
import com.library.common.Constants;
import com.library.entity.Reader;
import com.library.mapper.ReaderMapper;
import com.library.service.ReaderService;
import com.library.util.PasswordUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class ReaderServiceImpl extends ServiceImpl<ReaderMapper, Reader> implements ReaderService {

    @Override
    public IPage<Reader> listPage(Integer page, Integer size, String readerId, String name, String department, String grade, String status) {
        LambdaQueryWrapper<Reader> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(readerId)) {
            wrapper.eq(Reader::getReaderId, readerId);
        }
        if (StringUtils.isNotBlank(name)) {
            wrapper.like(Reader::getName, name);
        }
        if (StringUtils.isNotBlank(department)) {
            wrapper.like(Reader::getDepartment, department);
        }
        if (StringUtils.isNotBlank(grade)) {
            wrapper.eq(Reader::getGrade, grade);
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq(Reader::getStatus, status);
        }
        wrapper.orderByDesc(Reader::getCreateTime);
        return baseMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void addReader(Reader reader) {
        if (baseMapper.selectById(reader.getReaderId()) != null) {
            throw new BusinessException("读者号已存在");
        }
        if (StringUtils.isBlank(reader.getPasswordHash())) {
            reader.setPasswordHash(PasswordUtil.hash(reader.getReaderId()));
        }
        reader.setStatus(Constants.READER_NORMAL);
        reader.setTotalBorrowed(0);
        reader.setCurrentBorrowed(0);
        reader.setRemainingQuota(10);
        baseMapper.insert(reader);
    }

    @Override
    public void updateReader(String readerId, Reader reader) {
        Reader existing = baseMapper.selectById(readerId);
        if (existing == null) {
            throw new BusinessException("读者不存在");
        }
        reader.setReaderId(readerId);
        reader.setPasswordHash(existing.getPasswordHash());
        baseMapper.updateById(reader);
    }

    @Override
    public void cancelReader(String readerId) {
        Reader reader = baseMapper.selectById(readerId);
        if (reader == null) {
            throw new BusinessException("读者不存在");
        }
        if (reader.getCurrentBorrowed() > 0) {
            throw new BusinessException("该读者存在未归还图书，无法注销");
        }
        reader.setStatus(Constants.READER_CANCELLED);
        baseMapper.updateById(reader);
    }

    @Override
    public void updateStatus(String readerId, String status, String reason) {
        Reader reader = baseMapper.selectById(readerId);
        if (reader == null) {
            throw new BusinessException("读者不存在");
        }
        if (Constants.READER_CANCELLED.equals(status) && reader.getCurrentBorrowed() > 0) {
            throw new BusinessException("该读者存在未归还图书，无法注销");
        }
        reader.setStatus(status);
        baseMapper.updateById(reader);
    }

    @Override
    public Reader getStats(String readerId) {
        return baseMapper.selectById(readerId);
    }
}
