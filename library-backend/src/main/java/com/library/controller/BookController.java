package com.library.controller;

import com.library.annotation.RequireRole;
import com.library.common.Constants;
import com.library.common.PageResult;
import com.library.common.Result;
import com.library.entity.BookSku;
import com.library.entity.BookSpu;
import com.library.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/book")
public class BookController {

    @Autowired
    private BookService bookService;

    @GetMapping("/spu")
    public Result<PageResult<BookSpu>> listSpu(@RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "10") Integer size,
                                                String title, String author, Integer categoryId) {
        return Result.success(PageResult.of(bookService.listSpuPage(page, size, title, author, categoryId)));
    }

    @GetMapping("/spu/{isbn}")
    public Result<BookSpu> getSpu(@PathVariable String isbn) {
        return Result.success(bookService.getById(isbn));
    }

    @PostMapping("/spu")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> addSpu(@RequestBody BookSpu spu) {
        bookService.save(spu);
        return Result.success();
    }

    @PutMapping("/spu/{isbn}")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> updateSpu(@PathVariable String isbn, @RequestBody BookSpu spu) {
        spu.setIsbn(isbn);
        bookService.updateById(spu);
        return Result.success();
    }

    @DeleteMapping("/spu/{isbn}")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> deleteSpu(@PathVariable String isbn) {
        bookService.deleteSpu(isbn);
        return Result.success();
    }

    @GetMapping("/sku")
    public Result<PageResult<BookSku>> listSku(@RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "10") Integer size,
                                                String isbn, String status) {
        return Result.success(PageResult.of(bookService.listSkuPage(page, size, isbn, status)));
    }

    @PostMapping("/sku")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> addSku(@RequestBody BookSku sku) {
        bookService.addSku(sku);
        return Result.success();
    }

    @PutMapping("/sku/{barcode}")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> updateSku(@PathVariable String barcode, @RequestBody BookSku sku) {
        bookService.updateSku(barcode, sku);
        return Result.success();
    }

    @DeleteMapping("/sku/{barcode}")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> deleteSku(@PathVariable String barcode) {
        bookService.deleteSku(barcode);
        return Result.success();
    }

    @GetMapping("/available")
    public Result<PageResult<BookSpu>> available(@RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer size,
                                                  String title) {
        return Result.success(PageResult.of(bookService.listAvailableBooks(page, size, title)));
    }
}
