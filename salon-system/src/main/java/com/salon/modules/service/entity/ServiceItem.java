package com.salon.modules.service.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 服务项目表
 */
@Data
@TableName("sys_service")
public class ServiceItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类ID */
    private Long categoryId;

    /** 服务名称 */
    private String name;

    /** 价格 */
    private BigDecimal price;

    /** 服务时长（分钟） */
    private Integer durationMin;

    /** 封面图 */
    private String cover;

    /** 描述 */
    private String description;

    private Integer status;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
