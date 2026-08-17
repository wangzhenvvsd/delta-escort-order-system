package com.rygl.controller;

import com.rygl.dto.OrderRequest;
import com.rygl.dto.Result;
import com.rygl.entity.Order;
import com.rygl.entity.User;
import com.rygl.service.OrderService;
import com.rygl.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    /**
     * 创建订单（仅老板）
     */
    @PostMapping("/create")
    public Result<?> createOrder(@RequestHeader("Authorization") String token,
                                 @RequestBody OrderRequest request) {
        try {
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }
            Order order = orderService.createOrder(
                    user.getId(), request.getServiceId(), request.getQuantity(),
                    request.getGameRegion(), request.getGameId(),
                    request.getContactInfo(), request.getRemark());
            return Result.success("下单成功", order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 支付订单
     */
    @PostMapping("/pay/{orderId}")
    public Result<?> payOrder(@RequestHeader("Authorization") String token,
                               @PathVariable Long orderId) {
        try {
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }
            Order order = orderService.payOrder(orderId, user.getId());
            return Result.success("支付成功", order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取可接单的订单池（打手用）
     */
    @GetMapping("/available")
    public Result<?> getAvailableOrders(@RequestHeader("Authorization") String token) {
        try {
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }
            if (!"PLAYER".equals(user.getUserType())) {
                return Result.error("仅打手可查看订单池");
            }
            List<Order> orders = orderService.getAvailableOrders();
            return Result.success(orders);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 打手接单
     */
    @PostMapping("/{orderId}/accept")
    public Result<?> acceptOrder(@RequestHeader("Authorization") String token,
                                  @PathVariable Long orderId) {
        try {
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }
            Order order = orderService.acceptOrder(orderId, user.getId());
            return Result.success("接单成功", order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 完成订单
     */
    @PostMapping("/{orderId}/complete")
    public Result<?> completeOrder(@RequestHeader("Authorization") String token,
                                    @PathVariable Long orderId) {
        try {
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }
            Order order = orderService.completeOrder(orderId, user.getId());
            return Result.success("订单已完成", order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取打手接的订单列表
     */
    @GetMapping("/player-orders")
    public Result<?> getPlayerOrders(@RequestHeader("Authorization") String token,
                                      @RequestParam(required = false) String status) {
        try {
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }
            if (!"PLAYER".equals(user.getUserType())) {
                return Result.error("仅打手可查看接单列表");
            }
            List<Order> orders = orderService.getPlayerOrders(user.getId(), status);
            return Result.success(orders);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取订单列表（老板用）
     */
    @GetMapping("/list")
    public Result<?> getOrderList(@RequestHeader("Authorization") String token,
                                  @RequestParam(required = false) String status) {
        try {
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }
            List<Order> orders = orderService.getUserOrders(user.getId(), status);
            return Result.success(orders);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{orderId}")
    public Result<?> getOrderDetail(@RequestHeader("Authorization") String token,
                                    @PathVariable Long orderId) {
        try {
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }
            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消订单
     */
    @PostMapping("/{orderId}/cancel")
    public Result<?> cancelOrder(@RequestHeader("Authorization") String token,
                                  @PathVariable Long orderId) {
        try {
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }
            Order order = orderService.cancelOrder(orderId, user.getId());
            return Result.success("订单已取消", order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }


}
