package com.rygl.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.rygl.dto.Result;
import com.rygl.entity.Order;
import com.rygl.entity.PayConfig;
import com.rygl.entity.ServiceItem;
import com.rygl.entity.User;
import com.rygl.mapper.OrderMapper;
import com.rygl.mapper.PayConfigMapper;
import com.rygl.mapper.ServiceMapper;
import com.rygl.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Value("${admin.username:admin}")
    private String adminUsername;

    @Value("${admin.password:admin123}")
    private String adminPassword;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ServiceMapper serviceMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private PayConfigMapper payConfigMapper;

    // 简易 admin token（生产环境应使用 JWT + Redis）
    private final Map<String, Boolean> adminTokens = new HashMap<>();

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (adminUsername.equals(username) && adminPassword.equals(password)) {
            String token = UUID.randomUUID().toString().replace("-", "");
            adminTokens.put(token, true);
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("username", username);
            return Result.success(result);
        }
        return Result.error(401, "用户名或密码错误");
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<?> logout(@RequestHeader("Authorization") String token) {
        adminTokens.remove(token);
        return Result.success("已退出");
    }

    /**
     * 验证 token
     */
    private boolean checkToken(String token) {
        return token != null && adminTokens.containsKey(token);
    }

    // ==================== 文件上传 ====================

    @PostMapping("/upload/service-image")
    public Result<?> uploadServiceImage(@RequestHeader("Authorization") String token,
                                         @RequestParam("file") MultipartFile file) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        try {
            if (file.isEmpty()) {
                return Result.error("请选择图片文件");
            }
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("仅支持上传图片文件");
            }
            if (file.getSize() > 5 * 1024 * 1024) {
                return Result.error("图片大小不能超过5MB");
            }

            String ext = FileUtil.extName(file.getOriginalFilename());
            if (ext.isEmpty()) ext = "png";
            String fileName = "service_" + IdUtil.fastSimpleUUID() + "." + ext;

            File uploadDir = new File("uploads/services");
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            File dest = new File(uploadDir, fileName);
            file.transferTo(dest);

            String imageUrl = "/uploads/services/" + fileName;

            Map<String, String> result = new HashMap<>();
            result.put("url", imageUrl);
            result.put("fileName", fileName);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    // ==================== 仪表盘 ====================

    @GetMapping("/dashboard")
    public Result<?> dashboard(@RequestHeader("Authorization") String token) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        Map<String, Object> data = new HashMap<>();

        // 用户统计
        List<User> allUsers = userMapper.selectAllForAdmin(null, null);
        long bossCount = allUsers.stream().filter(u -> "BOSS".equals(u.getUserType())).count();
        long playerCount = allUsers.stream().filter(u -> "PLAYER".equals(u.getUserType())).count();
        data.put("totalUsers", allUsers.size());
        data.put("bossCount", bossCount);
        data.put("playerCount", playerCount);

        // 服务统计
        List<ServiceItem> allServices = serviceMapper.selectAllForAdmin();
        long onlineServices = allServices.stream().filter(s -> s.getStatus() == 1).count();
        data.put("totalServices", allServices.size());
        data.put("onlineServices", onlineServices);

        // 订单统计
        List<Order> allOrders = orderMapper.selectAllForAdmin(null, null);
        long pendingOrders = allOrders.stream().filter(o -> "pending".equals(o.getStatus())).count();
        long paidOrders = allOrders.stream().filter(o -> "paid".equals(o.getStatus())).count();
        long acceptedOrders = allOrders.stream().filter(o -> "accepted".equals(o.getStatus())).count();
        long completedOrders = allOrders.stream().filter(o -> "completed".equals(o.getStatus())).count();
        BigDecimal totalRevenue = allOrders.stream()
                .filter(o -> "completed".equals(o.getStatus()) || "accepted".equals(o.getStatus()) || "paid".equals(o.getStatus()))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        data.put("totalOrders", allOrders.size());
        data.put("pendingOrders", pendingOrders);
        data.put("paidOrders", paidOrders);
        data.put("acceptedOrders", acceptedOrders);
        data.put("completedOrders", completedOrders);
        data.put("totalRevenue", totalRevenue);

        // 最近7天订单量趋势（简化版）
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            Map<String, Object> day = new HashMap<>();
            day.put("date", "D-" + i);
            day.put("count", 0);
            day.put("amount", 0);
            trend.add(day);
        }
        data.put("trend", trend);

        return Result.success(data);
    }

    // ==================== 用户管理 ====================

    @GetMapping("/users")
    public Result<?> users(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String userType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        List<User> users = userMapper.selectAllForAdmin(keyword, userType);
        int total = users.size();
        int from = (page - 1) * pageSize;
        int to = Math.min(from + pageSize, total);
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", from < total ? users.subList(from, to) : Collections.emptyList());
        return Result.success(result);
    }

    @PutMapping("/users/{id}/status")
    public Result<?> updateUserStatus(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        int status = body.getOrDefault("status", 0);
        userMapper.updateStatus(id, status);
        return Result.success("更新成功");
    }

    @PutMapping("/users/{id}/balance")
    public Result<?> updateUserBalance(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        BigDecimal balance = new BigDecimal(body.get("balance").toString());
        userMapper.updateBalance(id, balance);
        return Result.success("更新成功");
    }

    // ==================== 服务管理 ====================

    @GetMapping("/services")
    public Result<?> services(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        List<ServiceItem> services = serviceMapper.selectAllForAdmin();
        int total = services.size();
        int from = (page - 1) * pageSize;
        int to = Math.min(from + pageSize, total);
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", from < total ? services.subList(from, to) : Collections.emptyList());
        return Result.success(result);
    }

    @PostMapping("/services")
    public Result<?> createService(
            @RequestHeader("Authorization") String token,
            @RequestBody ServiceItem service) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        if (service.getStatus() == null) service.setStatus(1);
        if (service.getSales() == null) service.setSales(0);
        if (service.getSortOrder() == null) service.setSortOrder(0);
        serviceMapper.insert(service);
        return Result.success(service);
    }

    @PutMapping("/services/{id}")
    public Result<?> updateService(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id,
            @RequestBody ServiceItem service) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        service.setId(id);
        serviceMapper.updateById(service);
        return Result.success("更新成功");
    }

    @PutMapping("/services/{id}/status")
    public Result<?> updateServiceStatus(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        int status = body.getOrDefault("status", 1);
        serviceMapper.updateStatus(id, status);
        return Result.success("更新成功");
    }

    @DeleteMapping("/services/{id}")
    public Result<?> deleteService(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        serviceMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @PostMapping("/services/batch-delete")
    public Result<?> batchDeleteService(
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, List<Long>> body) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        List<Long> ids = body.get("ids");
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的服务");
        }
        serviceMapper.deleteByIds(ids);
        return Result.success("已删除 " + ids.size() + " 项服务");
    }

    // ==================== 支付设置 ====================

    /**
     * 获取支付配置（敏感字段脱敏）
     */
    @GetMapping("/pay-config")
    public Result<?> getPayConfig(@RequestHeader("Authorization") String token) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        PayConfig config = payConfigMapper.selectById(1L);
        if (config == null) {
            return Result.success(null);
        }
        // 脱敏：密钥/私钥只保留后4位
        config.setApiV3Key(maskSecret(config.getApiV3Key()));
        config.setMerchantPrivateKey(maskSecret(config.getMerchantPrivateKey()));
        return Result.success(config);
    }

    /**
     * 保存支付配置（密钥字段以 **** 开头时保持原值不变）
     */
    @PutMapping("/pay-config")
    public Result<?> updatePayConfig(@RequestHeader("Authorization") String token,
                                     @RequestBody PayConfig config) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        PayConfig old = payConfigMapper.selectById(1L);
        if (old == null) {
            return Result.error("支付配置不存在");
        }
        config.setId(1L);
        // 密钥未修改则保留原值
        if (config.getApiV3Key() == null || config.getApiV3Key().startsWith("****")) {
            config.setApiV3Key(old.getApiV3Key());
        }
        if (config.getMerchantPrivateKey() == null || config.getMerchantPrivateKey().startsWith("****")) {
            config.setMerchantPrivateKey(old.getMerchantPrivateKey());
        }
        if (config.getEnabled() == null) {
            config.setEnabled(0);
        }
        payConfigMapper.update(config);
        return Result.success("保存成功");
    }

    private String maskSecret(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        if (value.length() <= 4) {
            return "****";
        }
        return "****" + value.substring(value.length() - 4);
    }

    // ==================== 订单管理 ====================

    @GetMapping("/orders")
    public Result<?> orders(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        List<Order> orders = orderMapper.selectAllForAdmin(status, keyword);
        int total = orders.size();
        int from = (page - 1) * pageSize;
        int to = Math.min(from + pageSize, total);
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", from < total ? orders.subList(from, to) : Collections.emptyList());
        return Result.success(result);
    }

    @GetMapping("/orders/{id}")
    public Result<?> orderDetail(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        if (!checkToken(token)) return Result.error(401, "未登录");
        Order order = orderMapper.selectById(id);
        if (order == null) return Result.error("订单不存在");
        return Result.success(order);
    }
}
