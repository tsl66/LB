package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("violation_record")
public class ViolationRecord {
    @TableId(type = IdType.AUTO)
    private Long violationId;
    private String readerId;
    private Long borrowId;
    private String type;
    private String detail;
    private String status;
    private BigDecimal fineAmount;
    private BigDecimal paidAmount;
    private LocalDateTime processTime;
    private String processorId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
