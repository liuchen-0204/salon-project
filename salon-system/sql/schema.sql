-- =====================================================
-- 时尚美发沙龙系统 数据库建表脚本
-- 数据库: MySQL 8.0+
-- =====================================================

CREATE DATABASE IF NOT EXISTS salon_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE salon_db;

-- ----------------------------
-- 1. 用户表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
  `password`    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `nickname`    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
  `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `role`        TINYINT      NOT NULL DEFAULT 0 COMMENT '角色:0顾客 1发型师 2管理员',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:0禁用 1启用',
  `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 2. 发型师表
-- ----------------------------
DROP TABLE IF EXISTS `sys_stylist`;
CREATE TABLE `sys_stylist` (
  `id`               BIGINT        NOT NULL AUTO_INCREMENT,
  `user_id`          BIGINT        NOT NULL COMMENT '关联用户ID',
  `real_name`        VARCHAR(50)   NOT NULL COMMENT '真实姓名',
  `title`            VARCHAR(100)  DEFAULT NULL COMMENT '职称',
  `intro`            VARCHAR(500)  DEFAULT NULL COMMENT '简介',
  `avatar`           VARCHAR(255)  DEFAULT NULL COMMENT '头像',
  `tags`             VARCHAR(255)  DEFAULT NULL COMMENT '擅长标签,逗号分隔',
  `rating`           DECIMAL(3,1)  DEFAULT 5.0 COMMENT '评分',
  `order_count`      INT           DEFAULT 0 COMMENT '接单量',
  `experience_years` INT           DEFAULT 0 COMMENT '从业年限',
  `store_id`         BIGINT        DEFAULT NULL,
  `status`           TINYINT       DEFAULT 1 COMMENT '0下架 1上架',
  `deleted`          TINYINT       DEFAULT 0,
  `create_time`      DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`      DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发型师表';

-- ----------------------------
-- 3. 服务分类表
-- ----------------------------
DROP TABLE IF EXISTS `sys_category`;
CREATE TABLE `sys_category` (
  `id`       BIGINT      NOT NULL AUTO_INCREMENT,
  `name`     VARCHAR(50) NOT NULL,
  `icon`     VARCHAR(50) DEFAULT NULL,
  `sort`     INT         DEFAULT 0,
  `status`   TINYINT     DEFAULT 1,
  `deleted`  TINYINT     DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务分类表';

-- ----------------------------
-- 4. 服务项目表
-- ----------------------------
DROP TABLE IF EXISTS `sys_service`;
CREATE TABLE `sys_service` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT,
  `category_id`   BIGINT        NOT NULL,
  `name`          VARCHAR(100)  NOT NULL,
  `price`         DECIMAL(10,2) NOT NULL,
  `duration_min`  INT           NOT NULL COMMENT '服务时长(分钟)',
  `cover`         VARCHAR(255)  DEFAULT NULL,
  `description`   VARCHAR(500)  DEFAULT NULL,
  `status`        TINYINT       DEFAULT 1,
  `deleted`       TINYINT       DEFAULT 0,
  `create_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务项目表';

-- ----------------------------
-- 5. 发型师作品表
-- ----------------------------
DROP TABLE IF EXISTS `biz_portfolio`;
CREATE TABLE `biz_portfolio` (
  `id`           BIGINT        NOT NULL AUTO_INCREMENT,
  `stylist_id`   BIGINT        NOT NULL,
  `title`        VARCHAR(100)  NOT NULL,
  `image_url`    VARCHAR(500)  NOT NULL,
  `description`  VARCHAR(500)  DEFAULT NULL,
  `tags`         VARCHAR(255)  DEFAULT NULL,
  `likes`        INT           DEFAULT 0,
  `views`        INT           DEFAULT 0,
  `audit_status` TINYINT       DEFAULT 1 COMMENT '0待审核 1通过 2拒绝',
  `deleted`      TINYINT       DEFAULT 0,
  `create_time`  DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`  DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_stylist` (`stylist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品表';

-- ----------------------------
-- 6. 预约订单表
-- ----------------------------
DROP TABLE IF EXISTS `biz_appointment`;
CREATE TABLE `biz_appointment` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT,
  `order_no`      VARCHAR(50)   NOT NULL COMMENT '订单号',
  `user_id`       BIGINT        NOT NULL,
  `stylist_id`    BIGINT        NOT NULL,
  `service_id`    BIGINT        NOT NULL,
  `appoint_time`  DATETIME      NOT NULL COMMENT '预约开始时间',
  `end_time`      DATETIME      DEFAULT NULL COMMENT '预约结束时间',
  `amount`        DECIMAL(10,2) NOT NULL,
  `status`        TINYINT       NOT NULL DEFAULT 0 COMMENT '0待支付 1已预约 2服务中 3已完成 4已取消 5已退款',
  `pay_no`        VARCHAR(50)   DEFAULT NULL,
  `pay_time`      DATETIME      DEFAULT NULL,
  `complete_time` DATETIME      DEFAULT NULL COMMENT '完成时间',
  `cancel_time`   DATETIME      DEFAULT NULL COMMENT '取消时间',
  `cancel_reason` VARCHAR(255)  DEFAULT NULL,
  `remark`        VARCHAR(255)  DEFAULT NULL,
  `deleted`       TINYINT       DEFAULT 0,
  `create_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_stylist_time` (`stylist_id`,`appoint_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约订单表';

-- ----------------------------
-- 7. 排期表
-- ----------------------------
DROP TABLE IF EXISTS `biz_schedule`;
CREATE TABLE `biz_schedule` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `stylist_id`  BIGINT      NOT NULL,
  `work_date`   DATE        NOT NULL,
  `time_slot`   VARCHAR(20) NOT NULL COMMENT '如 10:00-11:00',
  `status`      TINYINT     DEFAULT 0 COMMENT '0空闲 1已预约 2休息',
  `deleted`     TINYINT     DEFAULT 0,
  `create_time` DATETIME    DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stylist_date_slot` (`stylist_id`,`work_date`,`time_slot`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排期表';

-- ----------------------------
-- 8. 评价表
-- ----------------------------
DROP TABLE IF EXISTS `biz_review`;
CREATE TABLE `biz_review` (
  `id`             BIGINT        NOT NULL AUTO_INCREMENT,
  `appointment_id` BIGINT        NOT NULL,
  `user_id`        BIGINT        NOT NULL,
  `stylist_id`     BIGINT        NOT NULL,
  `rating`         TINYINT       NOT NULL COMMENT '1-5星',
  `content`        VARCHAR(500)  DEFAULT NULL,
  `images`         VARCHAR(1000) DEFAULT NULL,
  `reply`          VARCHAR(500)  DEFAULT NULL,
  `deleted`        TINYINT       DEFAULT 0,
  `create_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_stylist` (`stylist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ----------------------------
-- 9. 门店表
-- ----------------------------
DROP TABLE IF EXISTS `sys_store`;
CREATE TABLE `sys_store` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT,
  `name`           VARCHAR(100) NOT NULL,
  `address`        VARCHAR(255) DEFAULT NULL,
  `phone`          VARCHAR(20)  DEFAULT NULL,
  `business_hours` VARCHAR(100) DEFAULT NULL,
  `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店表';
