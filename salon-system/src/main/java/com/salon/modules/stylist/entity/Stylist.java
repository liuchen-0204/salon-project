package com.salon.modules.stylist.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 发型师扩展信息表
 */
@Data
@TableName("sys_stylist")
public class Stylist {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联用户ID */
    private Long userId;

    /** 真实姓名 */
    private String realName;

    /** 职称：首席设计师/高级染烫师等 */
    private String title;

    /** 个人简介 */
    private String intro;

    /** 头像 */
    private String avatar;

    /** 擅长标签，逗号分隔 */
    private String tags;

    /** 综合评分 */
    private BigDecimal rating;

    /** 累计接单量 */
    private Integer orderCount;

    /** 从业年限 */
    private Integer experienceYears;

    /** 所属门店ID */
    private Long storeId;

    /** 状态：0下架 1上架 */
    private Integer status;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
