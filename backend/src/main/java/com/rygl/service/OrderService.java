package com.rygl.service;

import cn.hutool.core.util.IdUtil;
import com.rygl.entity.Order;
import com.rygl.entity.ServiceItem;
import com.rygl.entity.User;
import com.rygl.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ServiceService serviceService;

    @Autowired
    private UserService userService;

    /**
     * 老板创建订单
     */
    @Transactional
    public Order createOrder(Long userId, Long serviceId, Integer quantity,
                             String gameRegion, String gameId, String contactInfo, String remark) {
        // 检查用户类型
        User user = userService.getUserById(userId);
        if (user == null || !"BOSS".equals(user.getUserType())) {
            throw new RuntimeException("只有老板才能下单");
        }

        ServiceItem service = serviceService.getServiceById(serviceId);
        if (service == null || service.getStatus() != 1) {
            throw new RuntimeException("服务不存在或已下架");
        }

        String orderNo = generateOrderNo();

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setServiceId(serviceId);
        order.setServiceName(service.getName());
        order.setUnitPrice(service.getPrice());
        order.setQuantity(quantity != null && quantity > 0 ? quantity : 1);
        order.setTotalAmount(service.getPrice().multiply(new BigDecimal(order.getQuantity())));
        order.setStatus("pending");
        order.setGameRegion(gameRegion);
        order.setGameId(gameId);
        order.setContactInfo(contactInfo);
        order.setRemark(remark);

        orderMapper.insert(order);
        return order;
    }

    /**
     * 支付订单（模拟）
     */
    @Transactional
    public Order payOrder(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (!"pending".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确，无法支付");
        }

        User user = userService.getUserById(userId);
        if (user.getBalance().compareTo(order.getTotalAmount()) < 0) {
            throw new RuntimeException("余额不足，请先充值");
        }

        // 扣减余额
        user.setBalance(user.getBalance().subtract(order.getTotalAmount()));
        userService.updateUser(user);

        // 更新订单为已支付（等待打手接单）
        orderMapper.updateStatus(orderId, "paid");
        order.setStatus("paid");
        return order;
    }

    /**
     * 打手接单
     */
    @Transactional
    public Order acceptOrder(Long orderId, Long playerId) {
        // 检查用户类型
        User player = userService.getUserById(playerId);
        if (player == null || !"PLAYER".equals(player.getUserType())) {
            throw new RuntimeException("只有打手才能接单");
        }

        // 检查打手是否有进行中的订单
        int activeCount = orderMapper.countActiveByPlayerId(playerId);
        if (activeCount > 0) {
            throw new RuntimeException("您有进行中的订单，请先完成后再接新单");
        }

        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!"paid".equals(order.getStatus())) {
            throw new RuntimeException("该订单已被接走或状态不正确");
        }
        if (order.getPlayerId() != null) {
            throw new RuntimeException("该订单已被其他打手接走");
        }

        orderMapper.acceptOrder(orderId, playerId, "accepted");
        order.setPlayerId(playerId);
        order.setStatus("accepted");
        return order;
    }

    /**
     * 打手完成订单
     */
    @Transactional
    public Order completeOrder(Long orderId, Long playerId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!"accepted".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }
        if (!playerId.equals(order.getPlayerId())) {
            throw new RuntimeException("无权操作该订单");
        }

        orderMapper.updateStatus(orderId, "completed");
        order.setStatus("completed");
        return order;
    }

    /**
     * 获取用户订单列表（老板用）
     */
    public List<Order> getUserOrders(Long userId, String status) {
        return orderMapper.selectByUserId(userId, status);
    }

    /**
     * 获取可接单的订单池（打手用）
     */
    public List<Order> getAvailableOrders() {
        return orderMapper.selectAvailable("paid");
    }

    /**
     * 获取打手接的订单列表
     */
    public List<Order> getPlayerOrders(Long playerId, String status) {
        return orderMapper.selectByPlayerId(playerId, status);
    }

    /**
     * 获取订单详情
     */
    public Order getOrderById(Long id) {
        return orderMapper.selectById(id);
    }

    /**
     * 取消订单（老板取消待支付订单）
     */
    @Transactional
    public Order cancelOrder(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (!"pending".equals(order.getStatus())) {
            throw new RuntimeException("只有待支付订单可以取消");
        }

        orderMapper.updateStatus(orderId, "cancelled");
        order.setStatus("cancelled");
        return order;
    }

    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();
        return "RY" + date + random;
    }
}
