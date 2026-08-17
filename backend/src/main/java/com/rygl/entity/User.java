package com.rygl.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class User {
    private Long id;
    private String openid;          // 微信openid
    private String userNo;          // 8位用户ID（对外展示）(Note: Code uses userNo but DB column is user_no)
    private String username;        // 用户名（账号登录用，也作为昵称）
    private String password;        // 密码（加密存储）
    private String nickname;        // 昵称（微信登录来自微信，账号注册同username）
    private String avatar;          // 头像URL
    private String phone;           // 手机号
    private BigDecimal balance;     // 账户余额
    private String userType;        // BOSS-老板 PLAYER-打手
    private Integer status;         // 0-正常 1-禁用
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
