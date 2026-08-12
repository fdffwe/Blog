-- =============================================
-- 博客系统 - 数据库结构修复迁移脚本（v2）
-- 修复「实体类与表结构不一致」问题，供已有数据库执行
-- 全新安装请直接使用 schema.sql + test-data.sql
-- =============================================

USE blog_system;

-- =============================================
-- 1. article 表补列（对应 Post 实体）
--    列名统一：view_count（浏览量）、is_deleted（逻辑删除）
-- =============================================
ALTER TABLE `article`
    ADD COLUMN `like_count`    INT     NOT NULL DEFAULT 0 COMMENT '点赞数' AFTER `view_count`,
    ADD COLUMN `comment_count` INT     NOT NULL DEFAULT 0 COMMENT '评论数' AFTER `like_count`,
    ADD COLUMN `sort_order`    INT     NOT NULL DEFAULT 0 COMMENT '排序字段，值越小越靠前' AFTER `comment_count`,
    ADD COLUMN `allow_comment` TINYINT NOT NULL DEFAULT 1 COMMENT '是否允许评论：0-否，1-是' AFTER `sort_order`;

-- =============================================
-- 2. category 表补列，唯一索引改普通索引（兼容软删除后重建同名分类）
-- =============================================
ALTER TABLE `category`
    ADD COLUMN `icon`       VARCHAR(500) DEFAULT NULL COMMENT '分类图标（Element Plus 图标类名）' AFTER `description`,
    ADD COLUMN `status`     TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用' AFTER `sort_order`,
    ADD COLUMN `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删，1-已删' AFTER `status`,
    DROP INDEX `uk_name`,
    ADD INDEX `idx_name` (`name`);

-- =============================================
-- 3. tag 表补列，唯一索引改普通索引（兼容软删除后重建同名标签）
-- =============================================
ALTER TABLE `tag`
    ADD COLUMN `description` VARCHAR(200) DEFAULT NULL COMMENT '标签描述' AFTER `name`,
    ADD COLUMN `sort_order`  INT NOT NULL DEFAULT 0 COMMENT '排序字段，值越小越靠前' AFTER `color`,
    ADD COLUMN `status`      TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用' AFTER `sort_order`,
    ADD COLUMN `is_deleted`  TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删，1-已删' AFTER `status`,
    DROP INDEX `uk_name`,
    ADD INDEX `idx_name` (`name`);

-- =============================================
-- 4. 测试账号密码修正为 123456 的 MD5（与后端 MD5 校验一致）
--    仅修正已存在的 admin 账号；新账号由注册接口按 MD5 生成
-- =============================================
UPDATE `sys_user` SET `password` = 'e10adc3949ba59abbe56e057f20f883e' WHERE `username` = 'admin';
