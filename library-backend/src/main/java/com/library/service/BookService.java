package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.library.entity.BookSku;
import com.library.entity.BookSpu;

public interface BookService extends IService<BookSpu> {
    IPage<BookSpu> listSpuPage(Integer page, Integer size, String title, String author, Integer categoryId);
    IPage<BookSku> listSkuPage(Integer page, Integer size, String isbn, String status);
    void addSku(BookSku sku);
    void updateSku(String barcode, BookSku sku);
    void deleteSpu(String isbn);
    void deleteSku(String barcode);
    IPage<BookSpu> listAvailableBooks(Integer page, Integer size, String title);
}
