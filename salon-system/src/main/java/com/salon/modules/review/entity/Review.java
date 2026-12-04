package com.salon.modules.review.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价表
 */
@Data
@TableName("biz_review")
public class Review {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 预约ID */
    private Long appointmentId;

    /** 顾客ID */
    private Long userId;

    /** 发型师ID */
    private Long stylistId;

    /** 评分 1-5 */
    private Integer rating;

    /** 评价内容 */
    private String content;

    /** 图片，逗号分隔 */
    private String images;

    /** 发型师回复 */
    private String reply;

    /** 关联订单号（非表字段，查询时回填，便于按订单检索） */
    @TableField(exist = false)
    private String orderNo;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
