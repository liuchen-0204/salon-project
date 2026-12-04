package com.salon.modules.portfolio.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发型师作品表
 */
@Data
@TableName("biz_portfolio")
public class Portfolio {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发型师ID */
    private Long stylistId;

    /** 标题 */
    private String title;

    /** 图片地址 */
    private String imageUrl;

    /** 描述 */
    private String description;

    /** 标签，逗号分隔 */
    private String tags;

    /** 点赞数 */
    private Integer likes;

    /** 浏览数 */
    private Integer views;

    /** 审核状态：0待审核 1通过 2拒绝 */
    private Integer auditStatus;

    /** 发型师姓名（非表字段，管理端查询时回填） */
    @TableField(exist = false)
    private String stylistName;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
