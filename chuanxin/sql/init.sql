-- ============================================================
-- 传薪（ChuanXin）数据库初始化脚本
-- 命名规范：小写下划线 / 布尔 is_ 前缀 / 唯一键 uk_ / 普通索引 idx_
-- ============================================================

CREATE DATABASE IF NOT EXISTS `chuanxin`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE `chuanxin`;

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`    VARCHAR(64)  NOT NULL                COMMENT '登录名',
  `password`    VARCHAR(100) NOT NULL                COMMENT '密码（BCrypt 密文）',
  `nickname`    VARCHAR(64)  DEFAULT NULL            COMMENT '昵称',
  `phone`       VARCHAR(20)  DEFAULT NULL            COMMENT '手机号',
  `email`       VARCHAR(100) DEFAULT NULL            COMMENT '邮箱',
  `avatar`      VARCHAR(255) DEFAULT NULL            COMMENT '头像相对路径',
  `role`        TINYINT      NOT NULL DEFAULT 2      COMMENT '角色：1 管理员 2 学生',
  `is_deleted`  TINYINT      NOT NULL DEFAULT 0      COMMENT '是否删除：0 否 1 是',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_phone` (`phone`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表';
