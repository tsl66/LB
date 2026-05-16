package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.dto.AbnormalReturnRequest;
import com.library.dto.BorrowRequest;
import com.library.entity.BorrowRecord;
import com.library.entity.ViolationRecord;

public interface BorrowService {
    void staffBorrow(BorrowRequest request, String operatorId);
    void staffReturn(String barcode, String operatorId);
    void abnormalReturn(AbnormalReturnRequest request, String operatorId);
    void selfBorrow(String barcode, String readerId);
    void selfReturn(String barcode, String readerId);
    IPage<BorrowRecord> listRecords(Integer page, Integer size, String readerId, String bookTitle, String status);
    IPage<BorrowRecord> myRecords(Integer page, Integer size, String readerId);
    IPage<ViolationRecord> listViolations(Integer page, Integer size, String readerId);
    void renew(Long borrowId, String readerId);
}
