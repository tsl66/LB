package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("borrow_record")
public class BorrowRecord {
    @TableId(type = IdType.AUTO)
    private Long borrowId;
    private String readerId;
    private String barcode;
    private String isbn;
    private String operatorId;
    private LocalDateTime borrowTime;
    private String borrowLocation;
    private LocalDate dueDate;
    private LocalDateTime returnDate;
    private Integer renewCount;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
