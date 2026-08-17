package com.rygl.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PayConfig {
    private Long id;                     // 配置ID（固定1）
    private String appid;                // 小程序AppID
    private String mchid;                // 微信支付商户号
    private String apiV3Key;             // API v3密钥
    private String merchantSerialNo;     // 商户API证书序列号
    private String merchantPrivateKey;   // 商户API私钥（PEM）
    private String notifyUrl;            // 支付回调地址
    private Integer enabled;             // 0-未启用 1-启用
    private LocalDateTime updatedAt;
}
