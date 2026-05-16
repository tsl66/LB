package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("book_sku")
public class BookSku {
    @TableId(type = IdType.INPUT)
    private String barcode;
    private String isbn;
    private String locationZone;
    private String locationShelf;
    private BigDecimal purchasePrice;
    private LocalDate purchaseDate;
    private String status;
    private Integer borrowCount;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
