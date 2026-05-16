package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("reservation")
public class Reservation {
    @TableId(type = IdType.AUTO)
    private Long reservationId;
    private String readerId;
    private String isbn;
    private LocalDateTime applyTime;
    private LocalDate deadline;
    private Integer priority;
    private String status;
    private Boolean remindStatus;
}
