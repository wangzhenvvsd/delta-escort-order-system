package com.rygl.controller;

import com.rygl.dto.LoginRequest;
import com.rygl.dto.Result;
import com.rygl.entity.User;
import com.rygl.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 微信登录
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody LoginRequest request) {
        try {
            return Result.success(userService.login(
                    request.getCode(), request.getNickname(), request.getAvatar(), request.getDeviceId()));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 账号密码注册
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody Map<String, String> body) {
        try {
            String username = body.get("username");
            String password = body.get("password");

            if (username == null || username.trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (password == null || password.length() < 6) {
                return Result.error("密码不能少于6位");
            }

            return Result.success(userService.register(username.trim(), password));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 账号密码登录
     */
    @PostMapping("/login/password")
    public Result<?> loginByPassword(@RequestBody Map<String, String> body) {
        try {
            String username = body.get("username");
            String password = body.get("password");

            if (username == null || username.trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (password == null || password.isEmpty()) {
                return Result.error("密码不能为空");
            }

            return Result.success(userService.loginByPassword(username.trim(), password));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    public Result<?> getUserInfo(@RequestHeader("Authorization") String token) {
        try {
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }
            // 不返回敏感信息
            user.setOpenid(null);
            user.setPassword(null);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 切换用户角色
     */
    @PutMapping("/type")
    public Result<?> switchUserType(@RequestHeader("Authorization") String token,
                                     @RequestParam String userType) {
        try {
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }
            if (!"BOSS".equals(userType) && !"PLAYER".equals(userType)) {
                return Result.error("角色类型无效，仅支持 BOSS 或 PLAYER");
            }
            user.setUserType(userType);
            userService.updateUser(user);
            String roleName = "BOSS".equals(userType) ? "老板" : "打手";
            return Result.success("角色切换成功：" + roleName);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/info")
    public Result<?> updateUserInfo(@RequestHeader("Authorization") String token,
                                    @RequestBody User user) {
        try {
            User currentUser = userService.getUserByToken(token);
            if (currentUser == null) {
                return Result.error(401, "未登录或token已过期");
            }
            user.setId(currentUser.getId());
            userService.updateUser(user);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 充值（模拟支付）
     */
    @PostMapping("/recharge")
    public Result<?> recharge(@RequestHeader("Authorization") String token,
                              @RequestBody Map<String, Object> body) {
        try {
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }
            Object amountObj = body.get("amount");
            if (amountObj == null || String.valueOf(amountObj).trim().isEmpty()) {
                return Result.error("充值金额不能为空");
            }
            BigDecimal amount;
            try {
                amount = new BigDecimal(String.valueOf(amountObj));
            } catch (NumberFormatException e) {
                return Result.error("充值金额格式不正确");
            }
            return Result.success(userService.recharge(user.getId(), amount));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 充值记录
     */
    @GetMapping("/recharges")
    public Result<?> getRechargeRecords(@RequestHeader("Authorization") String token) {
        try {
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }
            return Result.success(userService.getRechargeRecords(user.getId()));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
