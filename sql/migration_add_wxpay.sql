-- =============================================
-- 迁移脚本：微信支付
-- 1. 扩展充值表 t_recharge 增加微信支付字段
-- 2. 新增支付配置表 t_pay_config（后台可配置收款账户）
-- 执行方式：mysql -uroot -p123456 rygl_escort < migration_add_wxpay.sql
-- =============================================

USE rygl_escort;

-- 1. 扩展充值表
ALTER TABLE t_recharge
    ADD COLUMN openid VARCHAR(64) DEFAULT NULL COMMENT '用户openid' AFTER amount,
    ADD COLUMN prepay_id VARCHAR(64) DEFAULT NULL COMMENT '微信预支付ID' AFTER openid,
    ADD COLUMN transaction_id VARCHAR(64) DEFAULT NULL COMMENT '微信支付单号' AFTER prepay_id,
    ADD COLUMN paid_at DATETIME DEFAULT NULL COMMENT '支付时间' AFTER created_at;

-- 2. 支付配置表（单行 id=1）
CREATE TABLE IF NOT EXISTS t_pay_config (
    id BIGINT PRIMARY KEY COMMENT '配置ID（固定1）',
    appid VARCHAR(64) NOT NULL DEFAULT '' COMMENT '小程序AppID',
    mchid VARCHAR(64) NOT NULL DEFAULT '' COMMENT '微信支付商户号',
    api_v3_key VARCHAR(64) NOT NULL DEFAULT '' COMMENT 'API v3密钥',
    merchant_serial_no VARCHAR(64) NOT NULL DEFAULT '' COMMENT '商户API证书序列号',
    merchant_private_key TEXT COMMENT '商户API私钥（PEM格式）',
    notify_url VARCHAR(255) NOT NULL DEFAULT '' COMMENT '支付回调地址（需公网HTTPS）',
    enabled TINYINT NOT NULL DEFAULT 0 COMMENT '是否启用微信支付 0-否 1-是',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信支付配置表';

-- 初始化默认行
INSERT IGNORE INTO t_pay_config (id, appid, mchid, api_v3_key, merchant_serial_no, merchant_private_key, notify_url, enabled)
VALUES (1, '', '', '', '', '', '', '', 0);
