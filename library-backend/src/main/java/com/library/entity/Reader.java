package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("reader")
public class Reader {
    @TableId(type = IdType.INPUT)
    private String readerId;
    private String name;
    private String gender;
    private String department;
    private String grade;
    private String phone;
    private String email;
    private String status;
    private Integer totalBorrowed;
    private Integer currentBorrowed;
    private Integer remainingQuota;
    private LocalDate registerDate;
    private LocalDate expiryDate;
    private String passwordHash;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
