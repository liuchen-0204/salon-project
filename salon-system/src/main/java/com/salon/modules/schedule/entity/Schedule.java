package com.salon.modules.schedule.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 发型师排期表
 */
@Data
@TableName("biz_schedule")
public class Schedule {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发型师ID */
    private Long stylistId;

    /** 工作日期 */
    private LocalDate workDate;

    /** 时间段，如 10:00-11:00 */
    private String timeSlot;

    /** 状态：0空闲 1已预约 2休息 */
    private Integer status;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createTime;
}
