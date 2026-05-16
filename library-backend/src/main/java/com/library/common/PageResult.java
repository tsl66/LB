package com.library.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;

@Data
public class PageResult<T> {
    private List<T> records;
    private long total;
    private long current;
    private long size;

    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> pr = new PageResult<>();
        pr.setRecords(page.getRecords());
        pr.setTotal(page.getTotal());
        pr.setCurrent(page.getCurrent());
        pr.setSize(page.getSize());
        return pr;
    }
}
