package com.rygl.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String code;            // 微信登录code
    private String nickname;        // 用户昵称
    private String avatar;          // 用户头像
    private String deviceId;        // 设备标识（开发环境用于识别用户）
}
