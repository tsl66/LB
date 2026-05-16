package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("renew_record")
public class RenewRecord {
    @TableId(type = IdType.AUTO)
    private Long renewId;
    private Long borrowId;
    private String readerId;
    private LocalDateTime applyTime;
    private Integer extendDays;
    private LocalDate newDueDate;
}
