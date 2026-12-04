-- =====================================================
-- 时尚美发沙龙系统 种子数据
-- 说明：所有账号密码均为 123456（BCrypt 加密）
-- =====================================================
USE salon_db;

-- ----------------------------
-- 用户数据
-- ----------------------------
INSERT INTO `sys_user` (`id`, `username`, `password`, `phone`, `nickname`, `avatar`, `role`, `status`, `deleted`) VALUES
(1, 'admin', '$2a$10$pjLAjEEGCpMxakELoarxVeDt8gE/bZGnREBPSv1dw4EWps8c7W8Q2', '13800000000', '系统管理员', NULL, 2, 1, 0),
(2, 'kevin', '$2a$10$pjLAjEEGCpMxakELoarxVeDt8gE/bZGnREBPSv1dw4EWps8c7W8Q2', '13800000001', 'Kevin老师', '/images/stylist/kevin.jpg', 1, 1, 0),
(3, 'luna',  '$2a$10$pjLAjEEGCpMxakELoarxVeDt8gE/bZGnREBPSv1dw4EWps8c7W8Q2', '13800000002', 'Luna老师',  '/images/stylist/luna.jpg',  1, 1, 0),
(4, 'mia',   '$2a$10$pjLAjEEGCpMxakELoarxVeDt8gE/bZGnREBPSv1dw4EWps8c7W8Q2', '13800000003', 'Mia老师',   '/images/stylist/mia.jpg',   1, 1, 0),
(5, 'jack',  '$2a$10$pjLAjEEGCpMxakELoarxVeDt8gE/bZGnREBPSv1dw4EWps8c7W8Q2', '13800000004', 'Jack老师',  '/images/stylist/jack.jpg',  1, 1, 0),
(6, 'alice', '$2a$10$pjLAjEEGCpMxakELoarxVeDt8gE/bZGnREBPSv1dw4EWps8c7W8Q2', '13800000005', '爱丽丝',     NULL, 0, 1, 0),
(7, 'bob',   '$2a$10$pjLAjEEGCpMxakELoarxVeDt8gE/bZGnREBPSv1dw4EWps8c7W8Q2', '13800000006', '鲍勃',       NULL, 0, 1, 0),
(8, 'carol', '$2a$10$pjLAjEEGCpMxakELoarxVeDt8gE/bZGnREBPSv1dw4EWps8c7W8Q2', '13800000007', '卡罗尔',     NULL, 0, 1, 0);

-- ----------------------------
-- 发型师扩展信息
-- ----------------------------
INSERT INTO `sys_stylist` (`id`, `user_id`, `real_name`, `title`, `intro`, `avatar`, `tags`, `rating`, `order_count`, `experience_years`, `store_id`, `status`, `deleted`) VALUES
(1, 2, '陈志远', '首席设计师', '十年从业经验，擅长韩式气垫烫与潮色染发，曾赴韩国进修两年。', '/images/stylist/kevin.jpg', '韩式,染发,气垫烫', 4.9, 320, 10, 1, 1, 0),
(2, 3, '林小月', '高级造型师', '日系风格代表，擅长层次剪与空气刘海设计，作品多次登上时尚杂志。', '/images/stylist/luna.jpg', '日系,剪发,刘海', 4.8, 280, 8, 1, 1, 0),
(3, 4, '王美琪', '染烫专家', '专注染烫领域七年，精通植物染与无损烫发技术，注重发质健康。', '/images/stylist/mia.jpg', '染发,烫发,护理', 4.7, 250, 7, 1, 1, 0),
(4, 5, '张杰克', '资深设计师', '男士发型专家，擅长油头渐变与商务造型，深受都市白领喜爱。', '/images/stylist/jack.jpg', '男士,油头,渐变', 4.6, 200, 9, 1, 1, 0);

-- ----------------------------
-- 服务分类
-- ----------------------------
INSERT INTO `sys_category` (`id`, `name`, `icon`, `sort`, `status`, `deleted`) VALUES
(1, '剪发造型', 'scissors', 1, 1, 0),
(2, '染发专区', 'palette', 2, 1, 0),
(3, '烫发专区', 'barber', 3, 1, 0),
(4, '头皮护理', 'lotion', 4, 1, 0),
(5, '男士专区', 'man', 5, 1, 0);

-- ----------------------------
-- 服务项目
-- ----------------------------
INSERT INTO `sys_service` (`id`, `category_id`, `name`, `price`, `duration_min`, `cover`, `description`, `status`, `deleted`) VALUES
(1,  1, '洗剪吹基础套餐',     88.00,  60, NULL, '专业洗发+精剪+吹干造型，适合日常打理。', 1, 0),
(2,  1, '精剪造型设计',       168.00, 90, NULL, '根据脸型气质设计专属发型，含洗剪吹。', 1, 0),
(3,  1, '首席设计剪发',       268.00, 120, NULL, '首席设计师一对一服务，含造型建议。', 1, 0),
(4,  2, '植物健康染发',       388.00, 120, NULL, '天然植物染膏，温和不伤发，多色可选。', 1, 0),
(5,  2, '潮色时尚染发',       588.00, 150, NULL, '当季流行潮色，含褪色+染色+护理。', 1, 0),
(6,  2, '创意挑染',           688.00, 180, NULL, '个性化挑染设计，打造层次感与时尚感。', 1, 0),
(7,  3, '经典冷烫',           388.00, 120, NULL, '传统冷烫工艺，卷度自然持久。', 1, 0),
(8,  3, '热能塑型烫',         588.00, 150, NULL, '热烫技术，卷度弹性好，易打理。', 1, 0),
(9,  3, '韩式气垫烫',         688.00, 180, NULL, '韩式气垫烫，蓬松自然，显发量。', 1, 0),
(10, 4, '深层滋养护理',       198.00, 60,  NULL, '深层滋养发膜，修复受损发质。', 1, 0),
(11, 4, '鱼子酱精华护理',     598.00, 90,  NULL, '高端鱼子酱精华，深度修护干枯毛躁。', 1, 0),
(12, 5, '男士精剪',           128.00, 45, NULL, '男士专业剪发，含洗发与造型。', 1, 0),
(13, 5, '复古油头造型',       198.00, 60, NULL, '经典油头渐变修剪+定型造型。', 1, 0);

-- ----------------------------
-- 发型师作品
-- ----------------------------
INSERT INTO `biz_portfolio` (`id`, `stylist_id`, `title`, `image_url`, `description`, `tags`, `likes`, `views`, `audit_status`, `deleted`) VALUES
(1, 1, '韩式气垫烫中长发',     '/images/portfolio/p1.jpg', '自然蓬松的气垫烫，显发量又减龄。', '韩式,气垫烫,中长发', 328, 1520, 1, 0),
(2, 1, '雾感棕潮色染发',       '/images/portfolio/p2.jpg', '高级雾感棕色，显白又有质感。',     '染发,潮色,棕色',     256, 1180, 1, 0),
(3, 2, '日系层次剪锁骨发',     '/images/portfolio/p3.jpg', '清爽层次剪，修饰脸型显脸小。',     '日系,剪发,锁骨发',   412, 2010, 1, 0),
(4, 2, '空气刘海长直发',       '/images/portfolio/p4.jpg', '空气感刘海搭配柔顺长直发。',       '日系,刘海,长直发',   189,  890, 1, 0),
(5, 3, '玫瑰金渐变染发',       '/images/portfolio/p5.jpg', '浪漫玫瑰金渐变，温柔又时尚。',     '染发,渐变,玫瑰金',   503, 2450, 1, 0),
(6, 3, '无损羊毛卷烫发',       '/images/portfolio/p6.jpg', '可爱羊毛卷，发量少星人福音。',     '烫发,羊毛卷,可爱',   367, 1760, 1, 0),
(7, 4, '复古油头渐变',         '/images/portfolio/p7.jpg', '经典男士油头，干练商务风。',       '男士,油头,渐变',     221,  980, 1, 0),
(8, 4, '纹理烫短发',           '/images/portfolio/p8.jpg', '男士纹理烫，蓬松有型好打理。',     '男士,纹理烫,短发',   178,  760, 1, 0);

-- ----------------------------
-- 预约订单（示例：含已完成订单便于评价演示）
-- ----------------------------
INSERT INTO `biz_appointment` (`id`, `order_no`, `user_id`, `stylist_id`, `service_id`, `appoint_time`, `end_time`, `amount`, `status`, `pay_no`, `pay_time`, `cancel_reason`, `remark`, `deleted`) VALUES
(1, 'AP1700000000001', 6, 1, 2, '2024-11-10 14:00:00', '2024-11-10 15:30:00', 168.00, 3, 'PAY1700000000001', '2024-11-10 13:50:00', NULL, '想要显脸小的发型', 0),
(2, 'AP1700000000002', 7, 3, 5, '2024-11-12 10:00:00', '2024-11-12 12:30:00', 588.00, 3, 'PAY1700000000002', '2024-11-12 09:45:00', NULL, '喜欢冷色调', 0),
(3, 'AP1700000000003', 8, 2, 1, '2024-11-15 16:00:00', '2024-11-15 17:00:00', 88.00,  3, 'PAY1700000000003', '2024-11-15 15:50:00', NULL, NULL, 0),
(4, 'AP1700000000004', 6, 4, 13, '2024-11-18 11:00:00', '2024-11-18 12:00:00', 198.00, 1, 'PAY1700000000004', '2024-11-18 10:50:00', NULL, '商务场合', 0),
(5, 'AP1700000000005', 7, 1, 9, '2024-11-20 13:00:00', '2024-11-20 16:00:00', 688.00, 0, NULL, NULL, NULL, NULL, 0);

-- ----------------------------
-- 评价数据
-- ----------------------------
INSERT INTO `biz_review` (`id`, `appointment_id`, `user_id`, `stylist_id`, `rating`, `content`, `images`, `reply`, `deleted`) VALUES
(1, 1, 6, 1, 5, 'Kevin老师技术超好，剪出来的发型特别显脸小，朋友都说好看！', NULL, '感谢你的认可，下次再来~', 0),
(2, 2, 7, 3, 5, '染的颜色非常正，而且一点都不伤发质，Mia老师很专业。',     NULL, '谢谢支持，护发也要坚持哦', 0),
(3, 3, 8, 2, 4, '整体满意，就是等候时间稍长了一点，发型效果还是很棒的。',     NULL, '抱歉让你久等了，下次帮你安排好时间', 0);

-- ----------------------------
-- 排期数据（未来 3 天，每发型师每天 4 个时段）
-- ----------------------------
INSERT INTO `biz_schedule` (`stylist_id`, `work_date`, `time_slot`, `status`, `deleted`) VALUES
-- Kevin (stylist 1)
(1, CURDATE() + INTERVAL 1 DAY, '10:00-11:00', 0, 0),
(1, CURDATE() + INTERVAL 1 DAY, '13:00-14:00', 0, 0),
(1, CURDATE() + INTERVAL 1 DAY, '14:00-15:00', 0, 0),
(1, CURDATE() + INTERVAL 1 DAY, '16:00-17:00', 0, 0),
(1, CURDATE() + INTERVAL 2 DAY, '10:00-11:00', 0, 0),
(1, CURDATE() + INTERVAL 2 DAY, '13:00-14:00', 0, 0),
(1, CURDATE() + INTERVAL 2 DAY, '15:00-16:00', 0, 0),
(1, CURDATE() + INTERVAL 3 DAY, '11:00-12:00', 0, 0),
(1, CURDATE() + INTERVAL 3 DAY, '14:00-15:00', 0, 0),
-- Luna (stylist 2)
(2, CURDATE() + INTERVAL 1 DAY, '10:00-11:00', 0, 0),
(2, CURDATE() + INTERVAL 1 DAY, '11:00-12:00', 0, 0),
(2, CURDATE() + INTERVAL 1 DAY, '15:00-16:00', 0, 0),
(2, CURDATE() + INTERVAL 2 DAY, '13:00-14:00', 0, 0),
(2, CURDATE() + INTERVAL 2 DAY, '14:00-15:00', 0, 0),
(2, CURDATE() + INTERVAL 3 DAY, '10:00-11:00', 0, 0),
(2, CURDATE() + INTERVAL 3 DAY, '16:00-17:00', 0, 0),
-- Mia (stylist 3)
(3, CURDATE() + INTERVAL 1 DAY, '13:00-14:00', 0, 0),
(3, CURDATE() + INTERVAL 1 DAY, '14:00-15:00', 0, 0),
(3, CURDATE() + INTERVAL 2 DAY, '10:00-11:00', 0, 0),
(3, CURDATE() + INTERVAL 2 DAY, '15:00-16:00', 0, 0),
(3, CURDATE() + INTERVAL 3 DAY, '11:00-12:00', 0, 0),
(3, CURDATE() + INTERVAL 3 DAY, '13:00-14:00', 0, 0),
-- Jack (stylist 4)
(4, CURDATE() + INTERVAL 1 DAY, '10:00-11:00', 0, 0),
(4, CURDATE() + INTERVAL 1 DAY, '14:00-15:00', 0, 0),
(4, CURDATE() + INTERVAL 2 DAY, '11:00-12:00', 0, 0),
(4, CURDATE() + INTERVAL 2 DAY, '16:00-17:00', 0, 0),
(4, CURDATE() + INTERVAL 3 DAY, '10:00-11:00', 0, 0),
(4, CURDATE() + INTERVAL 3 DAY, '15:00-16:00', 0, 0);

-- ----------------------------
-- 门店数据
-- ----------------------------
INSERT INTO `sys_store` (`id`, `name`, `address`, `phone`, `business_hours`) VALUES
(1, '风尚美发沙龙（旗舰店）', '上海市静安区南京西路 1266 号 3 层', '021-88888888', '10:00 - 21:00');
