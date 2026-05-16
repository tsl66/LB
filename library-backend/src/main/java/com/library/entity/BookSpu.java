package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("book_spu")
public class BookSpu {
    @TableId(type = IdType.INPUT)
    private String isbn;
    private String title;
    private String subtitle;
    private String author;
    private String translator;
    private String publisher;
    private LocalDate publishDate;
    private Integer categoryId;
    private BigDecimal price;
    private String summary;
    private String coverUrl;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
