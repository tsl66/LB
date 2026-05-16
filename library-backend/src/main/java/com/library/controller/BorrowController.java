package com.library.controller;

import com.library.annotation.RequireRole;
import com.library.common.Constants;
import com.library.common.PageResult;
import com.library.common.Result;
import com.library.dto.AbnormalReturnRequest;
import com.library.dto.BorrowRequest;
import com.library.dto.RenewRequest;
import com.library.entity.BorrowRecord;
import com.library.entity.ViolationRecord;
import com.library.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/borrow")
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    @PostMapping("/staff-borrow")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> staffBorrow(@RequestBody BorrowRequest request, HttpServletRequest req) {
        borrowService.staffBorrow(request, (String) req.getAttribute("userId"));
        return Result.success();
    }

    @PostMapping("/staff-return")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> staffReturn(@RequestBody BorrowRequest request, HttpServletRequest req) {
        borrowService.staffReturn(request.getBarcode(), (String) req.getAttribute("userId"));
        return Result.success();
    }

    @PostMapping("/abnormal-return")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> abnormalReturn(@RequestBody AbnormalReturnRequest request, HttpServletRequest req) {
        borrowService.abnormalReturn(request, (String) req.getAttribute("userId"));
        return Result.success();
    }

    @PostMapping("/self-borrow")
    @RequireRole({Constants.ROLE_READER})
    public Result<?> selfBorrow(@RequestBody BorrowRequest request, HttpServletRequest req) {
        String readerId = (String) req.getAttribute("userId");
        borrowService.selfBorrow(request.getBarcode(), readerId);
        return Result.success();
    }

    @PostMapping("/self-return")
    @RequireRole({Constants.ROLE_READER})
    public Result<?> selfReturn(@RequestBody BorrowRequest request, HttpServletRequest req) {
        String readerId = (String) req.getAttribute("userId");
        borrowService.selfReturn(request.getBarcode(), readerId);
        return Result.success();
    }

    @GetMapping("/records")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<PageResult<BorrowRecord>> listRecords(@RequestParam(defaultValue = "1") Integer page,
                                                         @RequestParam(defaultValue = "10") Integer size,
                                                         String readerId, String bookTitle, String status) {
        return Result.success(PageResult.of(borrowService.listRecords(page, size, readerId, bookTitle, status)));
    }

    @GetMapping("/my-records")
    @RequireRole({Constants.ROLE_READER})
    public Result<PageResult<BorrowRecord>> myRecords(@RequestParam(defaultValue = "1") Integer page,
                                                       @RequestParam(defaultValue = "10") Integer size,
                                                       HttpServletRequest req) {
        String readerId = (String) req.getAttribute("userId");
        return Result.success(PageResult.of(borrowService.myRecords(page, size, readerId)));
    }

    @GetMapping("/violations")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<PageResult<ViolationRecord>> violations(@RequestParam(defaultValue = "1") Integer page,
                                                           @RequestParam(defaultValue = "10") Integer size,
                                                           String readerId) {
        return Result.success(PageResult.of(borrowService.listViolations(page, size, readerId)));
    }

    @PostMapping("/renew")
    @RequireRole({Constants.ROLE_READER})
    public Result<?> renew(@RequestBody RenewRequest request, HttpServletRequest req) {
        String readerId = (String) req.getAttribute("userId");
        borrowService.renew(request.getBorrowId(), readerId);
        return Result.success();
    }
}
