package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("staff_account")
public class StaffAccount {
    @TableId(type = IdType.INPUT)
    private String staffId;
    private String name;
    private String role;
    private String loginAccount;
    private String passwordHash;
    private Long permissionMask;
    private LocalDateTime lastLogin;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
