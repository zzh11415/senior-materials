-- ============================================================
-- 传薪扩展：公共讨论空间、邮箱验证码、头像
-- 用法：mysql -uroot -p file < chuanxin-extension.sql
-- ============================================================

-- 讨论帖
CREATE TABLE IF NOT EXISTS `post` (
  `postId` varchar(20) NOT NULL COMMENT '雪花 id',
  `userId` varchar(20) NOT NULL COMMENT '发帖人',
  `title` varchar(100) NOT NULL,
  `content` varchar(2000) NOT NULL,
  `commentCount` int NOT NULL DEFAULT 0,
  `status` int NOT NULL DEFAULT 0 COMMENT '0正常 1已删除',
  `createTime` varchar(25) DEFAULT NULL,
  PRIMARY KEY (`postId`),
  KEY `idx_post_user` (`userId`),
  KEY `idx_post_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论帖';

-- 讨论回复（parentId 为空是对帖子的回复，否则是对回复的回复）
CREATE TABLE IF NOT EXISTS `post_comment` (
  `postCommentId` bigint NOT NULL AUTO_INCREMENT,
  `postId` varchar(20) NOT NULL,
  `userId` varchar(20) NOT NULL,
  `content` varchar(1000) NOT NULL,
  `parentId` bigint DEFAULT NULL,
  `createTime` varchar(25) DEFAULT NULL,
  PRIMARY KEY (`postCommentId`),
  KEY `idx_pc_post` (`postId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论回复';

-- 邮箱验证码（找回密码 / 绑定邮箱）
CREATE TABLE IF NOT EXISTS `email_code` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(100) NOT NULL,
  `code` varchar(10) NOT NULL,
  `scene` varchar(20) NOT NULL COMMENT 'reset 找回密码 / bind 绑定邮箱',
  `expireTime` bigint NOT NULL COMMENT '过期时间戳(毫秒)',
  `used` int NOT NULL DEFAULT 0,
  `createTime` varchar(25) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_email_code` (`email`, `scene`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮箱验证码';
