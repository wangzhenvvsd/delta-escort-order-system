-- =============================================
-- 用户表新增 user_no 字段（8位用户ID）
-- =============================================

USE rygl_escort;

-- 添加 user_no 列
ALTER TABLE t_user ADD COLUMN user_no VARCHAR(8) DEFAULT NULL COMMENT '8位用户ID（对外展示）' AFTER openid;

-- 为已有用户生成 user_no（使用时间戳种子避免重复）
-- 注意：执行前请确认没有同名冲突
UPDATE t_user SET user_no = LPAD(FLOOR(RAND(id + UNIX_TIMESTAMP(created_at)) * 100000000), 8, '0') WHERE user_no IS NULL;

-- 添加唯一索引
ALTER TABLE t_user ADD UNIQUE INDEX uk_user_no (user_no);
