package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("system_rule")
public class SystemRule {
    @TableId(type = IdType.INPUT)
    private String ruleKey;
    private String ruleValue;
    private String description;
    private String scope;
    private LocalDateTime lastModified;
}
