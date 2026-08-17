package com.rygl.controller;

import com.rygl.service.WechatPayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信支付结果回调（微信服务器调用，无需登录token）
 */
@RestController
@RequestMapping("/api/pay")
public class PayNotifyController {

    @Autowired
    private WechatPayService wechatPayService;

    @PostMapping("/notify")
    public Map<String, String> notify(@RequestBody String body,
                                      @RequestHeader(value = "Wechatpay-Timestamp", required = false) String timestamp,
                                      @RequestHeader(value = "Wechatpay-Nonce", required = false) String nonce,
                                      @RequestHeader(value = "Wechatpay-Signature", required = false) String signature,
                                      @RequestHeader(value = "Wechatpay-Serial", required = false) String serial) {
        Map<String, String> success = new HashMap<>();
        success.put("code", "SUCCESS");
        success.put("message", "成功");

        Map<String, String> failed = new HashMap<>();
        failed.put("code", "FAIL");
        failed.put("message", "失败");

        if (timestamp == null || nonce == null || signature == null || serial == null) {
            return failed;
        }
        try {
            wechatPayService.handleNotify(body, timestamp, nonce, signature, serial);
            return success;
        } catch (Exception e) {
            return failed;
        }
    }
}
