package com.rygl.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ServiceItem {
    private Long id;
    private String name;            // 服务名称
    private String description;     // 服务描述
    private BigDecimal price;       // 价格
    private String icon;            // 图标URL
    private String category;        // 分类：escort-护航 coaching-教学 boss-带打boss task-任务
    private String detailImages;    // 详情图片，JSON数组
    private Integer duration;       // 预计时长（分钟）
    private String gameMode;        // 游戏模式
    private Integer sortOrder;      // 排序
    private Integer status;         // 0-下架 1-上架
    private Integer sales;          // 销量
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
