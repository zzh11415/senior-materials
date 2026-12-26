-- ============================================================
-- 传薪（ChuanXin）完整数据库导出（结构 + 数据）
-- 导出时间: 2026-12-25  源实例: MySQL 9.6 @ 127.0.0.1:3307  库: chuanxin
-- 导入: mysql -uroot -p chuanxin < chuanxin-full-dump.sql   （库需已存在）
--   或: 先执行 CREATE DATABASE IF NOT EXISTS chuanxin DEFAULT CHARSET utf8mb4;
-- 注意: user/users 表密码为 BCrypt 密文。管理员与学生的初始密码见 application-dev.yml（已脱敏为 change-me）
-- 幂等: CREATE TABLE IF NOT EXISTS；数据 INSERT 为固定 id，重复导入会主键冲突，属预期
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table: course
-- ----------------------------
CREATE TABLE IF NOT EXISTS `course` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `course_name` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `semester` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `course` (`id`, `course_name`, `created_at`, `semester`) VALUES
(1, '测试课程', '2026-12-22 16:00:19.342831', '2026春');
-- 1 rows

-- ----------------------------
-- Table: download_record
-- ----------------------------
CREATE TABLE IF NOT EXISTS `download_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `download_date` varchar(10) COLLATE utf8mb4_general_ci NOT NULL,
  `material_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_download` (`user_id`,`material_id`,`download_date`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `download_record` (`id`, `created_at`, `download_date`, `material_id`, `user_id`) VALUES
(1, '2026-12-22 16:00:45.590880', '2026-12-22', 1, 1),
(2, '2026-12-22 16:29:38.247742', '2026-12-22', 3, 4),
(3, '2026-12-22 16:30:19.422113', '2026-12-22', 4, 5),
(4, '2026-12-22 16:40:47.217066', '2026-12-22', 5, 6),
(5, '2026-12-22 16:44:21.683846', '2026-12-22', 6, 10),
(6, '2026-12-22 16:45:47.782860', '2026-12-22', 7, 12),
(7, '2026-12-25 14:16:21.401706', '2026-12-25', 1, 1),
(8, '2026-12-25 14:24:00.718020', '2026-12-25', 9, 13),
(9, '2026-12-25 18:38:50.659333', '2026-12-25', 10, 14),
(10, '2026-12-25 19:55:57.415697', '2026-12-25', 10, 16);
-- 10 rows

-- ----------------------------
-- Table: material
-- ----------------------------
CREATE TABLE IF NOT EXISTS `material` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `course_id` bigint NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(1000) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `download_count` int NOT NULL,
  `extend_name` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `file_name` varchar(255) COLLATE utf8mb4_general_ci NOT NULL,
  `file_size` bigint DEFAULT NULL,
  `file_url` varchar(500) COLLATE utf8mb4_general_ci NOT NULL,
  `grade` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `major` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `offline_reason` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `offline_time` datetime(6) DEFAULT NULL,
  `offline_user_id` bigint DEFAULT NULL,
  `status` int NOT NULL,
  `thanks_count` int NOT NULL,
  `title` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  `type` int NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `uploader_id` bigint NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `material` (`id`, `course_id`, `created_at`, `description`, `download_count`, `extend_name`, `file_name`, `file_size`, `file_url`, `grade`, `major`, `offline_reason`, `offline_time`, `offline_user_id`, `status`, `thanks_count`, `title`, `type`, `updated_at`, `uploader_id`) VALUES
(1, 1, '2026-12-22 16:00:19.540429', '修改后的描述', 2, 'txt', 'test.txt', 20, 'material/202612/360c25017d284505afd37db04c9e1743.txt', '2026', '计算机', NULL, NULL, NULL, 0, 1, '修改后的标题', 1, '2026-12-22 16:00:20.347129', 2),
(2, 1, '2026-12-22 16:13:33.323672', '修改后的描述', 0, 'txt', 'test.txt', 20, 'material/202612/333b1cc7139c40eebe951e8d036f6919.txt', '2026', '计算机', NULL, NULL, NULL, 0, 1, '修改后的标题', 1, '2026-12-22 16:13:34.149123', 2),
(3, 1, '2026-12-22 16:29:38.179367', '用于接口契约自测的资料', 1, 'txt', '自测资料.txt', 31, 'material/202612/18c5241a95204544b1dea6b639b4cd22.txt', '2023级', '计算机科学与技术', NULL, NULL, NULL, 0, 2, '接口自测资料', 1, '2026-12-22 16:29:39.033755', 4),
(4, 1, '2026-12-22 16:30:19.357769', '用于接口契约自测的资料', 1, 'txt', '自测资料.txt', 31, 'material/202612/708a2ca1863a4bdb825c2be1491cf84b.txt', '2023级', '计算机科学与技术', NULL, NULL, NULL, 0, 2, '接口自测资料', 1, '2026-12-22 16:30:20.218795', 5),
(5, 1, '2026-12-22 16:40:47.145376', '用于接口契约自测的资料', 1, 'txt', '自测资料.txt', 31, 'material/202612/6ace211e53f24cc5ba5e491f3e8e3f0c.txt', '2023级', '计算机科学与技术', NULL, NULL, NULL, 0, 2, '接口自测1797928847097', 1, '2026-12-22 16:40:48.034079', 6),
(6, 1, '2026-12-22 16:44:21.557975', '用于接口契约自测的资料', 1, 'txt', '自测资料.txt', 31, 'material/202612/c1bb2d0cc0514a52a5e2e0cfefc0c2d0.txt', '2023级', '计算机科学与技术', NULL, NULL, NULL, 0, 2, '接口自测1797929061475', 1, '2026-12-22 16:44:23.074182', 10),
(7, 1, '2026-12-22 16:45:47.619880', '作者修改后的描述', 1, 'txt', '自测资料.txt', 31, 'material/202612/75efacb81bea41f68369538bd57e8ec8.txt', '2023级', '计算机科学与技术', NULL, NULL, NULL, 0, 2, '接口自测9146275改', 1, '2026-12-22 16:45:49.333948', 12),
(8, 1, '2026-12-25 14:14:59.434056', '��ɾ��', 0, 'txt', 'test-upload.txt', 22, 'material/202612/1d06054b1ce94465ae8d83a4fcb2d3b5.txt', NULL, NULL, '接入验证清理', '2026-12-25 14:15:23.460405', 1, 1, 0, '������֤����', 3, '2026-12-25 14:15:23.461730', 1),
(9, 1, '2026-12-25 14:24:00.488790', '作者修改后的描述', 1, 'txt', '自测资料.txt', 31, 'material/202612/0d7450629b034cae96ae4a03a93f5152.txt', '2023级', '计算机科学与技术', NULL, NULL, NULL, 0, 2, '接口自测9839540改', 1, '2026-12-25 14:24:02.033085', 13),
(10, 1, '2026-12-25 18:38:31.775281', NULL, 2, 'docx', '数据结构期末实训任务单_学生空白版.docx', 42778, 'material/202612/7299a7c388eb4d4cafda4f80a429c198.docx', NULL, NULL, NULL, NULL, NULL, 0, 0, '数据结构期末实训任务单_学生空白版', 3, '2026-12-25 18:38:31.775281', 14),
(11, 1, '2026-12-25 19:56:16.558552', NULL, 0, 'doc', '综合练习二.doc', 49152, 'material/202612/af7d63e0775f4f78982872f79ea61844.doc', NULL, NULL, NULL, NULL, NULL, 0, 0, '综合练习二', 2, '2026-12-25 19:56:16.558552', 16);
-- 11 rows

-- ----------------------------
-- Table: material_comment
-- ----------------------------
CREATE TABLE IF NOT EXISTS `material_comment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `content` varchar(1000) COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `material_id` bigint NOT NULL,
  `parent_id` bigint DEFAULT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_comment_material` (`material_id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `material_comment` (`id`, `content`, `created_at`, `material_id`, `parent_id`, `user_id`) VALUES
(1, '一级评论', '2026-12-22 16:00:19.746297', 1, NULL, 2),
(2, '作者回复', '2026-12-22 16:00:19.854815', 1, 1, 2),
(3, '一级评论', '2026-12-22 16:13:33.650739', 2, NULL, 2),
(4, '作者回复', '2026-12-22 16:13:33.742243', 2, 3, 2),
(5, '这是一条一级评论', '2026-12-22 16:29:38.392141', 3, NULL, 4),
(6, '作者回复', '2026-12-22 16:29:38.421702', 3, 5, 4),
(7, '这是一条一级评论', '2026-12-22 16:30:19.577849', 4, NULL, 5),
(8, '作者回复', '2026-12-22 16:30:19.603949', 4, 7, 5),
(9, '这是一条一级评论', '2026-12-22 16:40:47.372220', 5, NULL, 6),
(10, '作者回复', '2026-12-22 16:40:47.404015', 5, 9, 6),
(11, '这是一条一级评论', '2026-12-22 16:44:21.968719', 6, NULL, 10),
(12, '作者回复', '2026-12-22 16:44:22.016313', 6, 11, 10),
(13, '这是一条一级评论', '2026-12-22 16:45:48.150703', 7, NULL, 12),
(14, '作者回复', '2026-12-22 16:45:48.201274', 7, 13, 12),
(15, '这是一条一级评论', '2026-12-25 14:24:01.037546', 9, NULL, 13),
(16, '作者回复', '2026-12-25 14:24:01.061550', 9, 15, 13);
-- 16 rows

-- ----------------------------
-- Table: post
-- ----------------------------
CREATE TABLE IF NOT EXISTS `post` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `comment_count` int NOT NULL,
  `content` varchar(2000) COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `status` int NOT NULL,
  `title` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `post` (`id`, `comment_count`, `content`, `created_at`, `status`, `title`, `user_id`) VALUES
(1, 1, '讨论区接口自测内容', '2026-12-22 16:26:20.872306', 1, '接口自测帖', 2),
(2, 1, '讨论区契约自测', '2026-12-22 16:29:39.121608', 1, '契约自测帖', 4),
(3, 1, '讨论区契约自测', '2026-12-22 16:30:20.311096', 1, '契约自测帖', 5),
(4, 5, '调试', '2026-12-22 16:40:04.938206', 0, '调试', 2),
(5, 0, 'csrf token 验证', '2026-12-22 16:40:47.057005', 1, '登录后立即发帖', 2),
(6, 1, '讨论区契约自测', '2026-12-22 16:40:48.142282', 1, '契约自测帖', 6),
(7, 0, 'csrf token 验证', '2026-12-22 16:44:21.400251', 1, '登录后立即发帖', 2),
(8, 1, '讨论区契约自测', '2026-12-22 16:44:23.242660', 1, '契约自测帖', 10),
(9, 0, 'csrf token 验证', '2026-12-22 16:45:47.306831', 1, '登录后立即发帖', 12),
(10, 1, '讨论区契约自测', '2026-12-22 16:45:49.493653', 1, '契约自测帖9146275', 12),
(11, 0, '前端接入验证自动发帖，可删除。', '2026-12-25 14:13:03.060244', 1, '接入验证帖', 1),
(12, 0, 'c', '2026-12-25 14:22:33.138343', 0, 't-curl', 1),
(13, 1, 'playwright 链路验证帖，稍后删除', '2026-12-25 14:23:23.918459', 1, '接入验证-可删', 1),
(14, 0, 'csrf token 验证', '2026-12-25 14:24:00.279074', 1, '登录后立即发帖', 13),
(15, 1, '讨论区契约自测', '2026-12-25 14:24:02.104406', 1, '契约自测帖9839540', 13);
-- 15 rows

-- ----------------------------
-- Table: post_comment
-- ----------------------------
CREATE TABLE IF NOT EXISTS `post_comment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `content` varchar(1000) COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `parent_id` bigint DEFAULT NULL,
  `post_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `post_comment` (`id`, `content`, `created_at`, `parent_id`, `post_id`, `user_id`) VALUES
(1, '自测回复', '2026-12-22 16:26:21.312666', NULL, 1, 2),
(2, '跟帖', '2026-12-22 16:29:39.142415', NULL, 2, 4),
(3, '跟帖', '2026-12-22 16:30:20.330999', NULL, 3, 5),
(4, '跟帖', '2026-12-22 16:40:48.162844', NULL, 6, 6),
(5, '跟帖', '2026-12-22 16:44:23.280285', NULL, 8, 10),
(6, '跟帖', '2026-12-22 16:45:49.529918', NULL, 10, 12),
(7, 'direct test', '2026-12-25 14:11:57.707658', NULL, 4, 1),
(8, 'proxy test', '2026-12-25 14:12:04.997942', NULL, 4, 1),
(9, 'ascii test', '2026-12-25 14:12:16.221533', NULL, 4, 1),
(10, 'ascii test2', '2026-12-25 14:12:16.313844', NULL, 4, 1),
(11, '中文测试', '2026-12-25 14:12:26.119413', NULL, 4, 1),
(12, '验证评论，可删', '2026-12-25 14:23:23.949300', NULL, 13, 1),
(13, '跟帖', '2026-12-25 14:24:02.123147', NULL, 15, 13);
-- 13 rows

-- ----------------------------
-- Table: thanks_record
-- ----------------------------
CREATE TABLE IF NOT EXISTS `thanks_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `material_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_thanks` (`user_id`,`material_id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `thanks_record` (`id`, `created_at`, `material_id`, `user_id`) VALUES
(1, '2026-12-22 16:00:19.592200', 1, 1),
(2, '2026-12-22 16:13:33.425434', 2, 1),
(3, '2026-12-22 16:29:38.329144', 3, 4),
(4, '2026-12-22 16:29:38.570964', 3, 2),
(5, '2026-12-22 16:30:19.517561', 4, 5),
(6, '2026-12-22 16:30:19.752885', 4, 2),
(7, '2026-12-22 16:40:47.310127', 5, 6),
(8, '2026-12-22 16:40:47.565795', 5, 2),
(9, '2026-12-22 16:44:21.843900', 6, 10),
(10, '2026-12-22 16:44:22.276168', 6, 2),
(11, '2026-12-22 16:45:48.039282', 7, 12),
(12, '2026-12-22 16:45:48.500166', 7, 2),
(13, '2026-12-25 14:24:00.912206', 9, 13),
(14, '2026-12-25 14:24:01.378747', 9, 2);
-- 14 rows

-- ----------------------------
-- Table: user
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录名',
  `password` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码（BCrypt 密文）',
  `nickname` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '昵称',
  `phone` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '邮箱',
  `avatar` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '头像相对路径',
  `role` tinyint NOT NULL DEFAULT '2' COMMENT '角色：1 管理员 2 学生',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '是否删除：0 否 1 是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `phone`, `email`, `avatar`, `role`, `is_deleted`, `create_time`, `update_time`) VALUES
(1, 'admin', '$2a$10$E8PpT3.mVAcrRXbdLAdb6.QDr0wCRFHT6eboOzU8oHJHZbLGeXUde', '平台管理员', NULL, NULL, NULL, 1, 0, '2026-12-22 15:12:05', '2026-12-22 15:12:05'),
(2, 'stu1', '$2a$10$aFvz0LnGLjeuITbSsVGvq.WrB57S/XHhgrWZflQ5Wh6bEpPaI171S', '小明', NULL, NULL, NULL, 2, 0, '2026-12-22 15:12:19', '2026-12-22 15:12:19');
-- 2 rows

-- ----------------------------
-- Table: users
-- ----------------------------
CREATE TABLE IF NOT EXISTS `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `avatar` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `password` varchar(255) COLLATE utf8mb4_general_ci NOT NULL,
  `role` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `username` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKr43af9ap4edm43mmtq01oddj6` (`username`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `users` (`id`, `avatar`, `created_at`, `email`, `password`, `role`, `username`) VALUES
(1, NULL, '2026-12-22 15:33:05.742201', NULL, '$2a$10$BeywVqMp0MaiqcqcHT.pj.EakeyFIHFQ5tiRO6y9/18ISgx9a0uQW', 'ROLE_ADMIN', 'admin'),
(2, NULL, '2026-12-22 15:33:40.532641', NULL, '$2a$10$amKBkTVBhLZ14cF1BlywQeJyKtPuNKyIICEEj1FqDnZhxvWvFFBoG', 'ROLE_USER', 'stu1'),
(3, NULL, '2026-12-22 16:01:06.589124', NULL, '$2a$10$7DBX.DMwArBUFywBEDPlROs8tjO1uvPyJJdamxC3dFvVb8Py2HclS', 'ROLE_USER', 'cx_test_student'),
(4, 'avatar/202612/13547224de3d42449e4c360808fb25e2.png', '2026-12-22 16:29:37.879226', 'probe1797928177633@example.com', '$2a$10$4N77gIwy42IGxELJygsc3OoXxxkHOm1g9LEI6tNqDUT/Idcca2Xfu', 'ROLE_USER', 'probe77699'),
(5, 'avatar/202612/f7bcc486d5d343a0a2cb7a1fe87456b6.png', '2026-12-22 16:30:19.062354', 'probe1797928218865@example.com', '$2a$10$a9oX4Vy1U6eNr69cUqZBqOZfl26Q85fKr2pyr2FXI27aIfTTE9hPO', 'ROLE_USER', 'probe18904'),
(6, 'avatar/202612/959ee23afa344a0990a199b42d5035dd.png', '2026-12-22 16:40:46.836754', 'probe1797928846694@example.com', '$2a$10$TH6./GO5hUvxBOxBPnrls.w7Pue/fQmC0Jk5kWMABoN7ut13uihYG', 'ROLE_USER', 'probe46720'),
(7, NULL, '2026-12-22 16:40:59.803677', 'rst59672@example.com', '$2a$10$JuAqk2btxqJ35vnistlD/eegaGgpnPsjIzFfuIsVhasH8dIpd/wk2', 'ROLE_USER', 'rst59672'),
(8, NULL, '2026-12-22 16:43:01.765236', 'rst81348@example.com', '$2a$10$HChuWuwQPmL6a2hk8a1LzuhINTY82VGBvdIe2YbdM5KzfIPGM6ACu', 'ROLE_USER', 'rst81348'),
(9, NULL, '2026-12-22 16:43:17.650346', 'rst997540@example.com', '$2a$10$nPZ2BJ9q0GO1I2NXLxOciu9DKA3aZPU2XWS2AhNsgw/T24RmHfUaK', 'ROLE_USER', 'rst997540'),
(10, 'avatar/202612/49627512e1d34d21b989ec3be06215b9.png', '2026-12-22 16:44:20.822231', 'probe1797929060428@example.com', '$2a$10$4JiXjj2ozHisSravYGX7tuBg/ilzQHd0dFt1keOA.qQb456hOEvq.', 'ROLE_USER', 'probe60517'),
(11, NULL, '2026-12-22 16:44:23.784816', 'rst63657@example.com', '$2a$10$s4nNVv6YZTmjy1loomKjO.JPJtM9h.gAZxPy3atF7.u2snDS7MnH2', 'ROLE_USER', 'rst63657'),
(12, 'avatar/202612/71dfdeea6fa54d539af20c015a9a5d3e.png', '2026-12-22 16:45:46.735107', 'probe9146275@example.com', '$2a$10$v.21z9jqq21Jj2aYFZJrcO3n3L8BKurS93AMYHiZvVmxaQ3rEVy.2', 'ROLE_USER', 'probe9146275'),
(13, 'avatar/202612/a5be3945a45b421c96cf366f384c8826.png', '2026-12-25 14:23:59.864834', 'probe9839540@example.com', '$2a$10$TqEhOKfspJtk1/jgT1gVYOXAqGglafei5Us08M6DSnih/UKZOCeuG', 'ROLE_USER', 'probe9839540'),
(14, NULL, '2026-12-25 14:31:04.815717', 'example1@example.com', '$2a$10$YCFwA6xyeLo00mNm7g3zFu8nPo9zRBRvS1GC41N4ztleb/Cw.PohO', 'ROLE_USER', 'zzh'),
(15, NULL, '2026-12-25 19:51:10.378459', 'example2@example.com', '$2a$10$XHd92i71sPDysEtumkGzTeWqDRH7WDfWZzRfGTRWvw6itVnLUc5Ae', 'ROLE_USER', 'admin112'),
(16, NULL, '2026-12-25 19:55:22.416627', 'example3@example.com', '$2a$10$DPwzHzsj6pdihs9U9F6X0uK6moZdmzVKDSuHcIJ5X/AbZLR8ZlsBK', 'ROLE_USER', 'zzhzzh');
-- 16 rows

SET FOREIGN_KEY_CHECKS = 1;