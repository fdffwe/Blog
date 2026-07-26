-- =============================================
-- sys_user 表补充 role 字段
-- =============================================

USE blog_system;

ALTER TABLE `sys_user`
    ADD COLUMN `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员' AFTER `status`;
