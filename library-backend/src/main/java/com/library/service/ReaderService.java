package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.library.entity.Reader;

public interface ReaderService extends IService<Reader> {
    IPage<Reader> listPage(Integer page, Integer size, String readerId, String name, String department, String grade, String status);
    void addReader(Reader reader);
    void updateReader(String readerId, Reader reader);
    void cancelReader(String readerId);
    void updateStatus(String readerId, String status, String reason);
    Reader getStats(String readerId);
}
