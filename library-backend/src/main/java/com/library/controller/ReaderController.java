package com.library.controller;

import com.library.annotation.RequireRole;
import com.library.common.Constants;
import com.library.common.PageResult;
import com.library.common.Result;
import com.library.entity.Reader;
import com.library.service.ReaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reader")
@RequireRole({Constants.ROLE_STAFF})
public class ReaderController {

    @Autowired
    private ReaderService readerService;

    @GetMapping
    public Result<PageResult<Reader>> list(@RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size,
                                            String readerId, String name, String department, String grade, String status) {
        return Result.success(PageResult.of(readerService.listPage(page, size, readerId, name, department, grade, status)));
    }

    @GetMapping("/{readerId}")
    public Result<Reader> get(@PathVariable String readerId) {
        return Result.success(readerService.getStats(readerId));
    }

    @PostMapping
    public Result<?> add(@RequestBody Reader reader) {
        readerService.addReader(reader);
        return Result.success();
    }

    @PutMapping("/{readerId}")
    public Result<?> update(@PathVariable String readerId, @RequestBody Reader reader) {
        readerService.updateReader(readerId, reader);
        return Result.success();
    }

    @DeleteMapping("/{readerId}")
    public Result<?> cancel(@PathVariable String readerId) {
        readerService.cancelReader(readerId);
        return Result.success();
    }

    @PutMapping("/{readerId}/status")
    public Result<?> updateStatus(@PathVariable String readerId, @RequestBody Map<String, String> body) {
        readerService.updateStatus(readerId, body.get("status"), body.get("reason"));
        return Result.success();
    }

    @GetMapping("/{readerId}/stats")
    public Result<Reader> stats(@PathVariable String readerId) {
        return Result.success(readerService.getStats(readerId));
    }
}
