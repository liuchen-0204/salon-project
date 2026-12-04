package com.salon.modules.appointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 预约订单表
 */
@Data
@TableName("biz_appointment")
public class Appointment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 顾客ID */
    private Long userId;

    /** 发型师ID */
    private Long stylistId;

    /** 服务ID */
    private Long serviceId;

    /** 预约开始时间 */
    private LocalDateTime appointTime;

    /** 预约结束时间 */
    private LocalDateTime endTime;

    /** 金额 */
    private BigDecimal amount;

    /** 状态：0待支付 1已预约 2服务中 3已完成 4已取消 5已退款 */
    private Integer status;

    /** 支付流水号 */
    private String payNo;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 完成时间 */
    private LocalDateTime completeTime;

    /** 取消时间 */
    private LocalDateTime cancelTime;

    /** 取消原因 */
    private String cancelReason;

    /** 备注 */
    private String remark;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
