-- =============================================
-- 迁移脚本：添加账号注册/登录支持
-- 适用已有数据库，添加 username/password 字段
-- 执行方式：mysql -u root -p123456 rygl_escort < migration_add_account.sql
-- =============================================

USE rygl_escort;

-- 添加用户名字段（唯一约束）
ALTER TABLE t_user ADD COLUMN username VARCHAR(64) DEFAULT NULL COMMENT '用户名（账号登录用）' AFTER openid;
ALTER TABLE t_user ADD COLUMN password VARCHAR(128) DEFAULT NULL COMMENT '密码（MD5加密）' AFTER username;

-- 添加用户名唯一索引
ALTER TABLE t_user ADD UNIQUE KEY uk_username (username);
