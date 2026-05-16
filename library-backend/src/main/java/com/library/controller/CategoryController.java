package com.library.controller;

import com.library.annotation.RequireRole;
import com.library.common.Constants;
import com.library.common.PageResult;
import com.library.common.Result;
import com.library.entity.Category;
import com.library.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    @RequireRole({Constants.ROLE_STAFF, Constants.ROLE_HR})
    public Result<PageResult<Category>> list(@RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "10") Integer size,
                                             String name) {
        return Result.success(PageResult.of(categoryService.listPage(page, size, name)));
    }

    @GetMapping("/all")
    public Result<List<Category>> all() {
        return Result.success(categoryService.list());
    }

    @PostMapping
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> add(@RequestBody Category category) {
        categoryService.save(category);
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> update(@PathVariable Integer id, @RequestBody Category category) {
        category.setCategoryId(id);
        categoryService.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> delete(@PathVariable Integer id) {
        categoryService.removeById(id);
        return Result.success();
    }
}
