package com.rygl.mapper;

import com.rygl.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderMapper {

    int insert(Order order);

    Order selectById(@Param("id") Long id);

    Order selectByOrderNo(@Param("orderNo") String orderNo);

    List<Order> selectByUserId(@Param("userId") Long userId, @Param("status") String status);

    // 获取可接单的订单池（已支付且无人接）
    List<Order> selectAvailable(@Param("status") String status);

    // 获取打手的订单列表
    List<Order> selectByPlayerId(@Param("playerId") Long playerId, @Param("status") String status);

    // 检查打手是否有进行中的订单
    int countActiveByPlayerId(@Param("playerId") Long playerId);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int updateById(Order order);

    // 打手接单
    int acceptOrder(@Param("id") Long id, @Param("playerId") Long playerId, @Param("status") String status);

    // 管理后台
    List<Order> selectAllForAdmin(@Param("status") String status, @Param("keyword") String keyword);
}
