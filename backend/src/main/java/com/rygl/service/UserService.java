package com.rygl.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.SecureUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.rygl.config.WechatConfig;
import com.rygl.entity.Recharge;
import com.rygl.entity.User;
import com.rygl.mapper.RechargeMapper;
import com.rygl.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RechargeMapper rechargeMapper;

    @Autowired
    private WechatPayService wechatPayService;

    @Autowired
    private WechatConfig wechatConfig;

    private final RestTemplate restTemplate = new RestTemplate();

    // 简易token缓存（生产环境应使用Redis）
    private final Map<String, Long> tokenStore = new ConcurrentHashMap<>();
    private final Map<Long, String> userTokenStore = new ConcurrentHashMap<>();

    /**
     * 微信登录
     */
    @Transactional
    public Map<String, Object> login(String code, String nickname, String avatar, String deviceId) {
        // 调用微信接口获取openid
        String openid = getOpenidFromWechat(code);
        if (openid == null) {
            // 开发环境：微信接口不可用，使用客户端持久化的deviceId识别用户
            // deviceId 存储在客户端本地，不随退出登录而丢失，确保同一设备始终登录同一账户
            if (deviceId != null && !deviceId.isEmpty()) {
                openid = "dev_" + deviceId;
            } else {
                // 极度兜底：连deviceId也没有，才用code的md5（每次不同，会创建重复账户）
                openid = "dev_" + SecureUtil.md5(code);
            }
        }

        // 查找或创建用户
        User user = userMapper.selectByOpenid(openid);
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setUserNo(generateUserNo());  // 自动生成8位用户ID
            user.setNickname(nickname != null ? nickname : "玩家" + IdUtil.fastSimpleUUID().substring(0, 6));
            user.setAvatar(avatar);
            user.setBalance(BigDecimal.ZERO);
            user.setUserType("BOSS");  // 默认注册为老板
            user.setStatus(0);
            userMapper.insert(user);
        } else {
            // 确保旧用户也有 userNo
            if (user.getUserNo() == null || user.getUserNo().isEmpty()) {
                user.setUserNo(generateUserNo());
            }
            // 更新用户信息
            if (nickname != null && !nickname.isEmpty()) {
                user.setNickname(nickname);
            }
            if (avatar != null && !avatar.isEmpty()) {
                user.setAvatar(avatar);
            }
            // 确保旧用户也有 userType
            if (user.getUserType() == null) {
                user.setUserType("BOSS");
            }
            userMapper.updateById(user);
        }

        // 生成token
        return buildLoginResult(user);
    }

    /**
     * 通过token获取用户信息
     */
    public User getUserByToken(String token) {
        Long userId = tokenStore.get(token);
        if (userId == null) {
            return null;
        }
        return userMapper.selectById(userId);
    }

    /**
     * 账号注册（用户名即昵称）
     */
    @Transactional
    public Map<String, Object> register(String username, String password) {
        // 校验用户名唯一
        User existUser = userMapper.selectByUsername(username);
        if (existUser != null) {
            throw new RuntimeException("该用户名已被注册");
        }

        // 创建用户
        User user = new User();
        user.setOpenid("acc_" + SecureUtil.md5(username + System.currentTimeMillis()));
        user.setUserNo(generateUserNo());  // 自动生成8位用户ID
        user.setUsername(username);
        user.setPassword(SecureUtil.md5(password + "rygl_salt")); // MD5加盐
        user.setNickname(username);  // 用户名即昵称
        user.setBalance(BigDecimal.ZERO);
        user.setUserType("BOSS");
        user.setStatus(0);
        userMapper.insert(user);

        // 生成token并返回
        return buildLoginResult(user);
    }

    /**
     * 账号密码登录
     */
    public Map<String, Object> loginByPassword(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        String hashedPassword = SecureUtil.md5(password + "rygl_salt");
        if (!hashedPassword.equals(user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        if (user.getStatus() == 1) {
            throw new RuntimeException("该账号已被禁用");
        }

        return buildLoginResult(user);
    }

    /**
     * 生成token并构建登录返回结果
     */
    private Map<String, Object> buildLoginResult(User user) {
        String token = SecureUtil.md5(user.getOpenid() + System.currentTimeMillis());
        tokenStore.put(token, user.getId());
        userTokenStore.put(user.getId(), token);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("userNo", user.getUserNo());
        result.put("nickname", user.getNickname());
        result.put("avatar", user.getAvatar());
        result.put("balance", user.getBalance());
        result.put("phone", user.getPhone());
        result.put("userType", user.getUserType());
        return result;
    }

    /**
     * 获取用户详情
     */
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    /**
     * 更新用户信息
     */
    public void updateUser(User user) {
        userMapper.updateById(user);
    }

    /**
     * 用户充值：
     * - 已配置微信支付且启用 → 创建待支付订单，返回小程序支付参数
     * - 未配置（开发/演示环境） → 模拟支付直接到账
     */
    @Transactional
    public Map<String, Object> recharge(Long userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }
        if (amount.compareTo(new BigDecimal("50000")) > 0) {
            throw new RuntimeException("单次充值金额不能超过50000元");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 生成充值单号：R + 时间戳 + 随机数
        String rechargeNo = "R" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", new Random().nextInt(10000));

        // 创建充值订单（初始待支付）
        Recharge record = new Recharge();
        record.setRechargeNo(rechargeNo);
        record.setUserId(userId);
        record.setAmount(amount);
        record.setOpenid(user.getOpenid());
        record.setStatus("pending");
        rechargeMapper.insert(record);

        // 已配置并启用微信支付 → 调微信统一下单
        if (wechatPayService.isPayEnabled()) {
            String prepayId = wechatPayService.createJsapiOrder(user, rechargeNo, amount);
            Map<String, String> payParams = wechatPayService.buildPayParams(prepayId);

            Map<String, Object> result = new HashMap<>();
            result.put("mode", "wxpay");
            result.put("rechargeNo", rechargeNo);
            result.put("amount", amount);
            result.put("payParams", payParams);
            return result;
        }

        // 未配置微信支付 → 模拟支付直接到账
        userMapper.addBalance(userId, amount);
        rechargeMapper.updateStatus(rechargeNo, "success", "SIMULATED", LocalDateTime.now());

        User updated = userMapper.selectById(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("mode", "simulated");
        result.put("rechargeNo", rechargeNo);
        result.put("amount", amount);
        result.put("balance", updated.getBalance());
        result.put("createdAt", record.getCreatedAt());
        return result;
    }

    /**
     * 获取充值记录
     */
    public List<Recharge> getRechargeRecords(Long userId) {
        return rechargeMapper.selectByUserId(userId);
    }

    /**
     * 生成唯一的8位数字用户ID
     */
    private String generateUserNo() {
        Random random = new Random();
        int maxRetry = 10;
        for (int i = 0; i < maxRetry; i++) {
            String userNo = String.format("%08d", random.nextInt(100000000));
            if (userMapper.selectByUserNo(userNo) == null) {
                return userNo;
            }
        }
        // 极端情况：冲突过多，使用时间戳后8位兜底
        return String.format("%08d", System.currentTimeMillis() % 100000000);
    }

    /**
     * 调用微信接口获取openid
     */
    private String getOpenidFromWechat(String code) {
        try {
            String url = String.format(
                    "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                    wechatConfig.getAppid(), wechatConfig.getSecret(), code);
            String response = restTemplate.getForObject(url, String.class);
            JSONObject json = JSON.parseObject(response);
            if (json.containsKey("openid")) {
                return json.getString("openid");
            }
        } catch (Exception e) {
            // 微信接口调用失败，返回null走开发模式
        }
        return null;
    }
}
