package com.rygl.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Recharge {
    private Long id;
    private String rechargeNo;      // 充值单号
    private Long userId;            // 用户ID
    private BigDecimal amount;      // 充值金额（元）
    private String openid;          // 用户openid
    private String prepayId;        // 微信预支付ID
    private String transactionId;   // 微信支付单号
    private String status;          // pending-待支付 success-成功 failed-失败
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}
