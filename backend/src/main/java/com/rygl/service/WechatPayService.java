package com.rygl.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.rygl.entity.PayConfig;
import com.rygl.entity.Recharge;
import com.rygl.entity.User;
import com.rygl.mapper.PayConfigMapper;
import com.rygl.mapper.RechargeMapper;
import com.rygl.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 微信支付 V3（JSAPI）对接
 * 文档：https://pay.weixin.qq.com/wiki/doc/apiv3/apis/chapter3_5_1.shtml
 */
@Service
public class WechatPayService {

    private static final String BASE_URL = "https://api.mch.weixin.qq.com";
    private static final String JSAPI_URL = BASE_URL + "/v3/pay/transactions/jsapi";
    private static final String CERTS_URL = BASE_URL + "/v3/certificates";

    @Autowired
    private PayConfigMapper payConfigMapper;

    @Autowired
    private RechargeMapper rechargeMapper;

    @Autowired
    private UserMapper userMapper;

    // 平台证书公钥缓存（serial_no -> PublicKey）
    private final Map<String, PublicKey> platformCertCache = new ConcurrentHashMap<>();

    /**
     * 判断支付配置是否可用（已启用且信息完整）
     */
    public boolean isPayEnabled() {
        PayConfig cfg = payConfigMapper.selectById(1L);
        return cfg != null && cfg.getEnabled() != null && cfg.getEnabled() == 1
                && isNotEmpty(cfg.getAppid()) && isNotEmpty(cfg.getMchid())
                && isNotEmpty(cfg.getApiV3Key()) && isNotEmpty(cfg.getMerchantSerialNo())
                && isNotEmpty(cfg.getMerchantPrivateKey()) && isNotEmpty(cfg.getNotifyUrl());
    }

    /**
     * 统一下单，返回 prepay_id
     */
    public String createJsapiOrder(User user, String rechargeNo, BigDecimal amount) {
        PayConfig cfg = payConfigMapper.selectById(1L);
        long timestamp = System.currentTimeMillis() / 1000;
        String nonce = IdUtil.fastSimpleUUID();
        String path = "/v3/pay/transactions/jsapi";

        Map<String, Object> body = new HashMap<>();
        body.put("appid", cfg.getAppid());
        body.put("mchid", cfg.getMchid());
        body.put("description", "余额充值");
        body.put("out_trade_no", rechargeNo);
        body.put("notify_url", cfg.getNotifyUrl());

        Map<String, Object> amountMap = new HashMap<>();
        amountMap.put("total", amount.multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP).intValue());
        amountMap.put("currency", "CNY");
        body.put("amount", amountMap);

        Map<String, Object> payer = new HashMap<>();
        payer.put("openid", user.getOpenid());
        body.put("payer", payer);

        String json = JSON.toJSONString(body);
        String signStr = "POST\n" + path + "\n" + timestamp + "\n" + nonce + "\n" + json + "\n";
        String signature = rsaSign(signStr, cfg.getMerchantPrivateKey());
        String auth = buildAuthHeader(cfg, timestamp, nonce, signature);

        String resp;
        try {
            resp = HttpUtil.createPost(JSAPI_URL)
                    .header("Authorization", auth)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .body(json)
                    .execute()
                    .body();
        } catch (Exception e) {
            throw new RuntimeException("微信支付网络异常：" + e.getMessage());
        }

        JSONObject jsonResp = JSON.parseObject(resp);
        String prepayId = jsonResp == null ? null : jsonResp.getString("prepay_id");
        if (prepayId == null || prepayId.isEmpty()) {
            String msg = jsonResp == null ? "下单失败" : jsonResp.getString("message");
            throw new RuntimeException("微信下单失败：" + (msg == null ? resp : msg));
        }
        return prepayId;
    }

    /**
     * 生成小程序调起支付所需参数
     */
    public Map<String, String> buildPayParams(String prepayId) {
        PayConfig cfg = payConfigMapper.selectById(1L);
        long timestamp = System.currentTimeMillis() / 1000;
        String nonce = IdUtil.fastSimpleUUID();
        String pkg = "prepay_id=" + prepayId;
        String signStr = cfg.getAppid() + "\n" + timestamp + "\n" + nonce + "\n" + pkg + "\n";
        String paySign = rsaSign(signStr, cfg.getMerchantPrivateKey());

        Map<String, String> params = new HashMap<>();
        params.put("timeStamp", String.valueOf(timestamp));
        params.put("nonceStr", nonce);
        params.put("package", pkg);
        params.put("signType", "RSA");
        params.put("paySign", paySign);
        return params;
    }

    /**
     * 处理支付结果回调（验签 + 解密 + 入账）
     * 返回 true 表示已成功处理
     */
    @Transactional
    public boolean handleNotify(String body, String timestampHeader, String nonceHeader,
                                String signatureHeader, String serialHeader) {
        PayConfig cfg = payConfigMapper.selectById(1L);

        // 1. 验签
        String signStr = timestampHeader + "\n" + nonceHeader + "\n" + body + "\n";
        PublicKey platformKey = getPlatformPublicKey(serialHeader, cfg);
        if (!verifySign(signStr, signatureHeader, platformKey)) {
            throw new RuntimeException("回调验签失败");
        }

        // 2. 解密 resource
        JSONObject json = JSON.parseObject(body);
        JSONObject resource = json.getJSONObject("resource");
        String plaintext = aesGcmDecrypt(cfg.getApiV3Key(),
                resource.getString("nonce"),
                resource.getString("associated_data"),
                resource.getString("ciphertext"));
        JSONObject payResult = JSON.parseObject(plaintext);

        String outTradeNo = payResult.getString("out_trade_no");
        String transactionId = payResult.getString("transaction_id");
        String tradeState = payResult.getString("trade_state");
        if (outTradeNo == null || !"SUCCESS".equals(tradeState)) {
            return false;
        }

        // 3. 幂等入账（updateStatus 带 AND status != 'success'）
        Recharge recharge = rechargeMapper.selectByRechargeNo(outTradeNo);
        if (recharge == null) {
            return false;
        }
        int updated = rechargeMapper.updateStatus(outTradeNo, "success", transactionId, LocalDateTime.now());
        if (updated > 0) {
            userMapper.addBalance(recharge.getUserId(), recharge.getAmount());
            return true;
        }
        return false;
    }

    // ==================== 签名 / 加密 ====================

    private String buildAuthHeader(PayConfig cfg, long timestamp, String nonce, String signature) {
        return String.format("WECHATPAY2-SHA256-RSA2048 mchid=\"%s\",nonce_str=\"%s\",timestamp=\"%s\",serial_no=\"%s\",signature=\"%s\"",
                cfg.getMchid(), nonce, timestamp, cfg.getMerchantSerialNo(), signature);
    }

    private String rsaSign(String message, String privateKeyPem) {
        try {
            PrivateKey privateKey = loadPrivateKey(privateKeyPem);
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey);
            signature.update(message.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signature.sign());
        } catch (Exception e) {
            throw new RuntimeException("商户签名失败：" + e.getMessage());
        }
    }

    private boolean verifySign(String message, String signature, PublicKey publicKey) {
        try {
            Signature sign = Signature.getInstance("SHA256withRSA");
            sign.initVerify(publicKey);
            sign.update(message.getBytes(StandardCharsets.UTF_8));
            return sign.verify(Base64.getDecoder().decode(signature));
        } catch (Exception e) {
            return false;
        }
    }

    private PrivateKey loadPrivateKey(String pem) {
        try {
            String content = pem.replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replace("-----BEGIN RSA PRIVATE KEY-----", "")
                    .replace("-----END RSA PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] keyBytes = Base64.getDecoder().decode(content);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            return KeyFactory.getInstance("RSA").generatePrivate(spec);
        } catch (Exception e) {
            throw new RuntimeException("商户私钥格式错误：" + e.getMessage());
        }
    }

    /**
     * 获取微信支付平台证书公钥（用于回调验签）
     */
    private PublicKey getPlatformPublicKey(String serialNo, PayConfig cfg) {
        PublicKey cached = platformCertCache.get(serialNo);
        if (cached != null) {
            return cached;
        }
        downloadPlatformCertificates(cfg);
        PublicKey key = platformCertCache.get(serialNo);
        if (key == null) {
            throw new RuntimeException("未找到对应的平台证书：" + serialNo);
        }
        return key;
    }

    private void downloadPlatformCertificates(PayConfig cfg) {
        long timestamp = System.currentTimeMillis() / 1000;
        String nonce = IdUtil.fastSimpleUUID();
        String path = "/v3/certificates";
        String signStr = "GET\n" + path + "\n" + timestamp + "\n" + nonce + "\n\n";
        String signature = rsaSign(signStr, cfg.getMerchantPrivateKey());
        String auth = buildAuthHeader(cfg, timestamp, nonce, signature);

        String resp;
        try {
            resp = HttpUtil.createGet(CERTS_URL)
                    .header("Authorization", auth)
                    .header("Accept", "application/json")
                    .execute()
                    .body();
        } catch (Exception e) {
            throw new RuntimeException("获取平台证书失败：" + e.getMessage());
        }

        JSONObject json = JSON.parseObject(resp);
        JSONArray data = json == null ? null : json.getJSONArray("data");
        if (data == null) {
            throw new RuntimeException("获取平台证书失败：" + (json == null ? resp : json.getString("message")));
        }
        for (int i = 0; i < data.size(); i++) {
            JSONObject cert = data.getJSONObject(i);
            String serial = cert.getString("serial_no");
            JSONObject enc = cert.getJSONObject("encrypt_certificate");
            String plainCert = aesGcmDecrypt(cfg.getApiV3Key(),
                    enc.getString("nonce"),
                    enc.getString("associated_data"),
                    enc.getString("ciphertext"));
            platformCertCache.put(serial, parseCertPublicKey(plainCert));
        }
    }

    private PublicKey parseCertPublicKey(String certPem) {
        try {
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            X509Certificate cert = (X509Certificate) cf.generateCertificate(
                    new ByteArrayInputStream(certPem.getBytes(StandardCharsets.UTF_8)));
            return cert.getPublicKey();
        } catch (Exception e) {
            throw new RuntimeException("解析平台证书失败：" + e.getMessage());
        }
    }

    private String aesGcmDecrypt(String apiV3Key, String nonce, String associatedData, String ciphertext) {
        try {
            SecretKeySpec key = new SecretKeySpec(apiV3Key.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8));
            cipher.init(Cipher.DECRYPT_MODE, key, spec);
            if (associatedData != null && !associatedData.isEmpty()) {
                cipher.updateAAD(associatedData.getBytes(StandardCharsets.UTF_8));
            }
            return new String(cipher.doFinal(Base64.getDecoder().decode(ciphertext)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("回调数据解密失败：" + e.getMessage());
        }
    }

    private boolean isNotEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }
}
