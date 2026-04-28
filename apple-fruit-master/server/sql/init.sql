CREATE DATABASE IF NOT EXISTS apple_fruit DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE apple_fruit;

DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `permissions` VARCHAR(255) DEFAULT 'admin' COMMENT '权限标识 superAdmin:超级管理员 admin:普通管理员',
    `status` TINYINT DEFAULT 1 COMMENT '状态 1:启用 0:禁用',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除 1:已删除 0:未删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `gender` TINYINT DEFAULT 0 COMMENT '性别 0:未知 1:男 2:女',
    `status` TINYINT DEFAULT 1 COMMENT '状态 1:启用 0:禁用',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除 1:已删除 0:未删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

INSERT INTO `admin` (`username`, `password`, `avatar`, `permissions`, `status`) VALUES
('admin', '$2a$10$iQz4rS49zLwAUjEB1j6bGev9B1.QFqtNQslUaJe85tgaosP0.5cLu', 'https://gcore.jsdelivr.net/gh/zxwk1998/image/avatar/avatar_1.png', 'superAdmin', 1),
('manager', '$2a$10$iQz4rS49zLwAUjEB1j6bGev9B1.QFqtNQslUaJe85tgaosP0.5cLu', 'https://gcore.jsdelivr.net/gh/zxwk1998/image/avatar/avatar_2.png', 'admin', 1);

INSERT INTO `user` (`username`, `password`, `nickname`, `avatar`, `phone`, `email`, `gender`, `status`) VALUES
('zhangsan', '$2a$10$iQz4rS49zLwAUjEB1j6bGev9B1.QFqtNQslUaJe85tgaosP0.5cLu', '张三', 'https://gcore.jsdelivr.net/gh/zxwk1998/image/avatar/avatar_1.png', '13800138001', 'zhangsan@example.com', 1, 1),
('lisi', '$2a$10$iQz4rS49zLwAUjEB1j6bGev9B1.QFqtNQslUaJe85tgaosP0.5cLu', '李四', 'https://gcore.jsdelivr.net/gh/zxwk1998/image/avatar/avatar_2.png', '13800138002', 'lisi@example.com', 2, 1),
('wangwu', '$2a$10$iQz4rS49zLwAUjEB1j6bGev9B1.QFqtNQslUaJe85tgaosP0.5cLu', '王五', 'https://gcore.jsdelivr.net/gh/zxwk1998/image/avatar/avatar_3.png', '13800138003', 'wangwu@example.com', 1, 1);
