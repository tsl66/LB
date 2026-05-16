package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.library.entity.Category;

public interface CategoryService extends IService<Category> {
    IPage<Category> listPage(Integer page, Integer size, String name);
}
