package com.rygl.dto;

import lombok.Data;

@Data
public class OrderRequest {
    private Long userId;            // 用户ID
    private Long serviceId;         // 服务ID
    private Integer quantity;       // 数量，默认1
    private String gameRegion;      // 游戏大区
    private String gameId;          // 游戏ID
    private String contactInfo;     // 联系方式
    private String remark;          // 备注
}
