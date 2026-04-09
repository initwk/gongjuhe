-- =============================================
-- ToolBox Database Schema
-- =============================================

CREATE DATABASE IF NOT EXISTS toolbox DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE toolbox;

-- ---------------------------------------------
-- sys_user 用户表
-- ---------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `is_vip` TINYINT NOT NULL DEFAULT 0 COMMENT '是否VIP 0-否 1-是',
    `vip_expire_time` DATETIME DEFAULT NULL COMMENT 'VIP过期时间',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ---------------------------------------------
-- vip_order VIP订单表
-- ---------------------------------------------
DROP TABLE IF EXISTS `vip_order`;
CREATE TABLE `vip_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单编号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `plan_type` TINYINT NOT NULL COMMENT '套餐类型 1-月卡 2-年卡',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '金额',
    `pay_type` TINYINT NOT NULL COMMENT '支付方式 1-微信 2-支付宝',
    `pay_status` TINYINT NOT NULL DEFAULT 0 COMMENT '支付状态 0-待支付 1-已支付 2-已退款 3-已关闭',
    `transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '第三方交易号',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `expire_time` DATETIME DEFAULT NULL COMMENT 'VIP到期时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_pay_status` (`pay_status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='VIP订单表';

-- ---------------------------------------------
-- app_version 应用版本表
-- ---------------------------------------------
DROP TABLE IF EXISTS `app_version`;
CREATE TABLE `app_version` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version_code` INT NOT NULL COMMENT '版本编号',
    `version_name` VARCHAR(20) NOT NULL COMMENT '版本名称',
    `platform` VARCHAR(20) NOT NULL COMMENT '平台 android/ios',
    `download_url` VARCHAR(500) NOT NULL COMMENT '下载地址',
    `force_update` TINYINT NOT NULL DEFAULT 0 COMMENT '是否强制更新 0-否 1-是',
    `update_log` TEXT DEFAULT NULL COMMENT '更新日志',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_platform_version` (`platform`, `version_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='应用版本表';

-- ---------------------------------------------
-- 种子数据
-- ---------------------------------------------
-- 密码 123456 的BCrypt加密结果
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `is_vip`, `status`)
VALUES ('zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张三', 0, 1);

-- 示例版本数据
INSERT INTO `app_version` (`version_code`, `version_name`, `platform`, `download_url`, `force_update`, `update_log`)
VALUES (1, '1.0.0', 'android', 'https://yourdomain.com/download/toolbox-1.0.0.apk', 0, '1. 首次发布');
