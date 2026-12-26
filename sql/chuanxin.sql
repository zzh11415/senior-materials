-- ============================================================
-- 传薪（ChuanXin）数据库脚本
-- 依赖：奇文网盘已有的 file 库与 user/role/user_role 表
-- 用法：mysql -uroot -p file < chuanxin.sql
-- ============================================================

-- 课程分类（C03：学期 -> 课程）
CREATE TABLE IF NOT EXISTS `course` (
  `courseId` bigint NOT NULL AUTO_INCREMENT,
  `semester` varchar(20) NOT NULL COMMENT '学期，如 第一学期',
  `courseName` varchar(50) NOT NULL COMMENT '课程名',
  `createTime` varchar(25) DEFAULT NULL,
  PRIMARY KEY (`courseId`),
  UNIQUE KEY `uk_course` (`semester`, `courseName`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程分类';

-- 资料
CREATE TABLE IF NOT EXISTS `material` (
  `materialId` varchar(20) NOT NULL COMMENT '雪花 id',
  `title` varchar(100) NOT NULL COMMENT '标题',
  `courseId` bigint NOT NULL COMMENT '所属课程',
  `type` int NOT NULL DEFAULT 1 COMMENT '1笔记 2真题 3课件 4经验贴 5其他',
  `major` varchar(50) DEFAULT NULL COMMENT '适用专业',
  `grade` varchar(20) DEFAULT NULL COMMENT '适用年级',
  `description` varchar(1000) DEFAULT NULL COMMENT '描述',
  `filePath` varchar(500) NOT NULL COMMENT '服务器本地相对路径',
  `fileName` varchar(200) NOT NULL COMMENT '原始文件名（含扩展名）',
  `extendName` varchar(50) DEFAULT NULL COMMENT '扩展名',
  `fileSize` bigint DEFAULT 0 COMMENT '字节',
  `uploaderId` varchar(20) NOT NULL COMMENT '上传者 userId',
  `downloadCount` int NOT NULL DEFAULT 0 COMMENT '下载次数（防刷计数）',
  `thanksCount` int NOT NULL DEFAULT 0 COMMENT '感谢数',
  `status` int NOT NULL DEFAULT 0 COMMENT '0上架 1已下架',
  `offlineReason` varchar(255) DEFAULT NULL COMMENT '下架原因',
  `offlineUserId` varchar(20) DEFAULT NULL COMMENT '下架操作人',
  `offlineTime` varchar(25) DEFAULT NULL,
  `createTime` varchar(25) DEFAULT NULL,
  `updateTime` varchar(25) DEFAULT NULL,
  PRIMARY KEY (`materialId`),
  KEY `idx_material_course` (`courseId`),
  KEY `idx_material_type` (`type`),
  KEY `idx_material_status` (`status`),
  KEY `idx_material_uploader` (`uploaderId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资料';

-- 下载记录（防刷：同一人同一资料同一天只计一次）
CREATE TABLE IF NOT EXISTS `download_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `userId` varchar(20) NOT NULL,
  `materialId` varchar(20) NOT NULL,
  `downloadDate` varchar(10) NOT NULL COMMENT 'yyyy-MM-dd',
  `createTime` varchar(25) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_download` (`userId`, `materialId`, `downloadDate`),
  KEY `idx_download_material` (`materialId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='下载记录';

-- 感谢记录（一人一份资料一次）
CREATE TABLE IF NOT EXISTS `thanks_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `userId` varchar(20) NOT NULL,
  `materialId` varchar(20) NOT NULL,
  `createTime` varchar(25) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_thanks` (`userId`, `materialId`),
  KEY `idx_thanks_material` (`materialId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='感谢记录';

-- 评论 / 回复（parentId 为空是评论，否则是对某条评论的回复）
CREATE TABLE IF NOT EXISTS `comment` (
  `commentId` bigint NOT NULL AUTO_INCREMENT,
  `materialId` varchar(20) NOT NULL,
  `userId` varchar(20) NOT NULL,
  `content` varchar(500) NOT NULL,
  `parentId` bigint DEFAULT NULL,
  `createTime` varchar(25) DEFAULT NULL,
  PRIMARY KEY (`commentId`),
  KEY `idx_comment_material` (`materialId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论';

-- 课程种子数据
INSERT INTO `course` (`semester`, `courseName`, `createTime`) VALUES
('第一学期', '高等数学', '2026-12-22 12:00:00'),
('第一学期', '程序设计基础', '2026-12-22 12:00:00'),
('第二学期', '数据结构', '2026-12-22 12:00:00'),
('第二学期', 'Java 程序设计', '2026-12-22 12:00:00'),
('第三学期', '数据库原理', '2026-12-22 12:00:00'),
('第三学期', '计算机网络', '2026-12-22 12:00:00'),
('第四学期', '软件工程', '2026-12-22 12:00:00'),
('第四学期', '操作系统', '2026-12-22 12:00:00')
ON DUPLICATE KEY UPDATE `courseName` = VALUES(`courseName`);
