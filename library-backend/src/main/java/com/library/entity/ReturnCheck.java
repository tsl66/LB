package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("return_check")
public class ReturnCheck {
    @TableId(type = IdType.AUTO)
    private Long checkId;
    private Long borrowId;
    private LocalDateTime returnTime;
    private Integer conditionScore;
    private String abnormalNote;
}
