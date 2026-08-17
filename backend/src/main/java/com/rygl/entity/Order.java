package com.rygl.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Order {
    private Long id;
    private String orderNo;         // 订单编号
    private Long userId;            // 下单用户ID（老板）
    private Long playerId;          // 接单打手ID
    private Long serviceId;         // 服务ID
    private String serviceName;     // 服务名称（冗余）
    private BigDecimal unitPrice;   // 单价
    private Integer quantity;       // 数量
    private BigDecimal totalAmount; // 总金额
    private String status;          // pending-待支付 paid-已支付(待接单) accepted-已接单(进行中) completed-已完成 cancelled-已取消 refunded-已退款
    private String gameRegion;      // 大区
    private String gameId;          // 游戏ID
    private String contactInfo;     // 联系方式
    private String remark;          // 备注
    private Integer rating;         // 评价 1-5
    private String review;          // 评价内容
    private String playerNickname;  // 接单打手昵称（管理员视图用，非DB字段）
    private String userNickname;    // 下单老板昵称（管理员视图用，非DB字段）
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
