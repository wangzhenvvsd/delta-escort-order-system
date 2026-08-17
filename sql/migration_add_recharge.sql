-- =============================================
-- 迁移脚本：新增充值记录表 t_recharge
-- 适用于已存在的数据库升级
-- 执行方式：mysql -u root -p rygl_escort < migration_add_recharge.sql
-- =============================================

USE rygl_escort;

CREATE TABLE IF NOT EXISTS t_recharge (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '充值ID',
    recharge_no VARCHAR(32) NOT NULL COMMENT '充值单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    amount DECIMAL(10, 2) NOT NULL COMMENT '充值金额（元）',
    status VARCHAR(20) NOT NULL DEFAULT 'success' COMMENT '状态：success-成功 failed-失败',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '充值时间',
    UNIQUE KEY uk_recharge_no (recharge_no),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值记录表';
