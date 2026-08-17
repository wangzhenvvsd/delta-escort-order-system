-- =============================================
-- 三角洲行动护航点单系统 - 数据库初始化脚本
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS rygl_escort DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE rygl_escort;

-- ----------------------------
-- 用户表
-- ----------------------------
-- 注意：生产环境请注释掉 DROP 语句，改用 ALTER TABLE
-- DROP TABLE IF EXISTS t_user;
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    openid VARCHAR(128) NOT NULL COMMENT '微信openid',
    user_no VARCHAR(8) DEFAULT NULL COMMENT '8位用户ID（对外展示）',
    username VARCHAR(64) DEFAULT NULL COMMENT '用户名（账号登录用）',
    password VARCHAR(128) DEFAULT NULL COMMENT '密码（MD5加密）',
    nickname VARCHAR(64) DEFAULT '' COMMENT '昵称',
    avatar VARCHAR(512) DEFAULT '' COMMENT '头像URL',
    phone VARCHAR(20) DEFAULT '' COMMENT '手机号',
    balance DECIMAL(10, 2) DEFAULT 0.00 COMMENT '账户余额',
    user_type VARCHAR(10) NOT NULL DEFAULT 'BOSS' COMMENT '用户类型：BOSS-老板 PLAYER-打手',
    status TINYINT DEFAULT 0 COMMENT '状态：0-正常 1-禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_openid (openid),
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_user_no (user_no),
    INDEX idx_user_type (user_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 服务项目表
-- ----------------------------
-- 注意：生产环境请注释掉 DROP 语句
-- DROP TABLE IF EXISTS t_service;
CREATE TABLE IF NOT EXISTS t_service (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '服务ID',
    name VARCHAR(128) NOT NULL COMMENT '服务名称',
    description TEXT COMMENT '服务描述',
    price DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '价格（元）',
    icon VARCHAR(512) DEFAULT '' COMMENT '图标URL',
    category VARCHAR(32) NOT NULL DEFAULT 'escort' COMMENT '分类：escort-护航 coaching-教学 boss-带打boss task-任务',
    detail_images TEXT COMMENT '详情图片，JSON数组',
    duration INT DEFAULT 0 COMMENT '预计时长（分钟）',
    game_mode VARCHAR(64) DEFAULT '' COMMENT '游戏模式',
    sort_order INT DEFAULT 0 COMMENT '排序值',
    status TINYINT DEFAULT 1 COMMENT '状态：0-下架 1-上架',
    sales INT DEFAULT 0 COMMENT '销量',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务项目表';

-- ----------------------------
-- 订单表
-- ----------------------------
-- 注意：生产环境请注释掉 DROP 语句
-- DROP TABLE IF EXISTS t_order;
CREATE TABLE IF NOT EXISTS t_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    order_no VARCHAR(32) NOT NULL COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '下单用户ID（老板）',
    player_id BIGINT DEFAULT NULL COMMENT '接单打手ID',
    service_id BIGINT NOT NULL COMMENT '服务ID',
    service_name VARCHAR(128) DEFAULT '' COMMENT '服务名称',
    unit_price DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '单价',
    quantity INT DEFAULT 1 COMMENT '数量',
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '总金额',
    status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending-待支付 paid-已支付（待接单） accepted-已接单（进行中） completed-已完成 cancelled-已取消 refunded-已退款',
    game_region VARCHAR(64) DEFAULT '' COMMENT '游戏大区',
    game_id VARCHAR(128) DEFAULT '' COMMENT '游戏ID',
    contact_info VARCHAR(128) DEFAULT '' COMMENT '联系方式',
    remark VARCHAR(512) DEFAULT '' COMMENT '备注',
    rating TINYINT DEFAULT NULL COMMENT '评价：1-5分',
    review VARCHAR(512) DEFAULT '' COMMENT '评价内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_order_no (order_no),
    INDEX idx_user_id (user_id),
    INDEX idx_player_id (player_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ----------------------------
-- 充值记录表
-- ----------------------------
-- 注意：生产环境请注释掉 DROP 语句
-- DROP TABLE IF EXISTS t_recharge;
CREATE TABLE IF NOT EXISTS t_recharge (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '充值ID',
    recharge_no VARCHAR(32) NOT NULL COMMENT '充值单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    amount DECIMAL(10, 2) NOT NULL COMMENT '充值金额（元）',
    openid VARCHAR(64) DEFAULT NULL COMMENT '用户openid',
    prepay_id VARCHAR(64) DEFAULT NULL COMMENT '微信预支付ID',
    transaction_id VARCHAR(64) DEFAULT NULL COMMENT '微信支付单号',
    status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态：pending-待支付 success-成功 failed-失败',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '充值时间',
    paid_at DATETIME DEFAULT NULL COMMENT '支付时间',
    UNIQUE KEY uk_recharge_no (recharge_no),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值记录表';

-- ----------------------------
-- 微信支付配置表（后台可配置收款账户）
-- ----------------------------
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

INSERT IGNORE INTO t_pay_config (id, appid, mchid, api_v3_key, merchant_serial_no, merchant_private_key, notify_url, enabled)
VALUES (1, '', '', '', '', '', '', '', 0);

-- ----------------------------
-- 初始化服务数据
-- ----------------------------
INSERT INTO t_service (name, description, price, icon, category, detail_images, duration, game_mode, sort_order, status, sales) VALUES
('青铜护航', '专业护航，带你稳定上分，轻松上钻。适合新手玩家，每局15-20分钟。', 29.90, '', 'escort', '[]', 20, '排位模式', 1, 1, 1280),
('黄金护航', '高效冲段，胜率保障，专业车队护航。', 49.90, '', 'escort', '[]', 20, '排位模式', 2, 1, 960),
('钻石护航', '顶尖大神带队，冲王者必备，高效稳定。', 99.90, '', 'escort', '[]', 20, '排位模式', 3, 1, 520),
('基础教学', '一对一指导，从基础操作到进阶技巧。', 39.90, '', 'coaching', '[]', 60, '全部模式', 1, 1, 380),
('进阶教学', '高级战术指导，点位教学，枪法提升。', 69.90, '', 'coaching', '[]', 60, '全部模式', 2, 1, 240),
('BOSS挑战', '顶尖大神带队，挑战最高难度BOSS。', 19.90, '', 'boss', '[]', 30, 'PVE模式', 1, 1, 860),
('日常任务', '代做每日任务，省时省力。', 9.90, '', 'task', '[]', 30, '全部模式', 1, 1, 1560),
('周常任务', '代做周常任务，奖励拿满。', 29.90, '', 'task', '[]', 60, '全部模式', 2, 1, 720);
