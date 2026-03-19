package com.oralstar.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oralstar.common.ApiResponse;
import com.oralstar.dto.CreatePaymentRequest;
import com.oralstar.dto.PaymentResponse;
import com.oralstar.dto.WxPayCallbackRequest;
import com.oralstar.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * 创建支付订单
     * POST /api/v1/payment/create
     * 
     * @param request 创建支付请求
     * @param httpRequest HTTP请求（用于获取用户openid）
     * @return 支付参数
     */
    @PostMapping("/create")
    public ApiResponse<PaymentResponse> createPayment(
            @Valid @RequestBody CreatePaymentRequest request,
            HttpServletRequest httpRequest) {
        
        // 从请求属性中获取用户openid（由JWT拦截器设置）
        String userOpenid = (String) httpRequest.getAttribute("userOpenid");
        if (userOpenid == null || userOpenid.isEmpty()) {
            return ApiResponse.error(401, "请先登录");
        }

        try {
            // 检查用户是否已是VIP
            if (paymentService.isUserVip(userOpenid)) {
                return ApiResponse.error(400, "您已是永久会员");
            }

            // 创建支付订单
            PaymentResponse response = paymentService.createPaymentOrder(userOpenid, request);
            return ApiResponse.success(response);
        } catch (IllegalArgumentException e) {
            log.warn("创建支付订单参数错误: {}", e.getMessage());
            return ApiResponse.error(400, e.getMessage());
        } catch (IllegalStateException e) {
            log.warn("创建支付订单状态错误: {}", e.getMessage());
            return ApiResponse.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("创建支付订单失败", e);
            return ApiResponse.error(500, "支付服务暂时不可用");
        }
    }

    /**
     * 查询订单状态
     * GET /api/v1/payment/status/{orderNo}
     * 
     * @param orderNo 订单号
     * @param httpRequest HTTP请求
     * @return 订单状态
     */
    @GetMapping("/status/{orderNo}")
    public ApiResponse<String> getOrderStatus(
            @PathVariable String orderNo,
            HttpServletRequest httpRequest) {
        
        String userOpenid = (String) httpRequest.getAttribute("userOpenid");
        if (userOpenid == null || userOpenid.isEmpty()) {
            return ApiResponse.error(401, "请先登录");
        }

        var order = paymentService.getOrderByOrderNo(orderNo);
        if (order == null) {
            return ApiResponse.error(404, "订单不存在");
        }

        // 验证订单归属
        if (!userOpenid.equals(order.getUserOpenid())) {
            return ApiResponse.error(403, "无权查看此订单");
        }

        return ApiResponse.success(order.getStatus());
    }

    /**
     * 检查用户VIP状态
     * GET /api/v1/payment/vip-status
     * 
     * @param httpRequest HTTP请求
     * @return 是否是VIP
     */
    @GetMapping("/vip-status")
    public ApiResponse<Boolean> checkVipStatus(HttpServletRequest httpRequest) {
        String userOpenid = (String) httpRequest.getAttribute("userOpenid");
        if (userOpenid == null || userOpenid.isEmpty()) {
            return ApiResponse.error(401, "请先登录");
        }

        boolean isVip = paymentService.isUserVip(userOpenid);
        return ApiResponse.success(isVip);
    }

    /**
     * 微信支付回调接口
     * POST /api/v1/payment/callback
     * 
     * 微信支付V3版本回调通知
     * 注意：此接口不需要JWT认证，由微信服务器直接调用
     * 
     * @param httpRequest HTTP请求
     * @return 微信要求的响应格式
     */
    @PostMapping(value = "/callback", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> handlePaymentCallback(HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 1. 读取请求体
            StringBuilder requestBody = new StringBuilder();
            try (BufferedReader reader = httpRequest.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    requestBody.append(line);
                }
            }
            String body = requestBody.toString();
            log.info("收到微信支付回调: {}", body);

            // 2. 获取请求头中的签名信息
            String signature = httpRequest.getHeader("Wechatpay-Signature");
            String timestamp = httpRequest.getHeader("Wechatpay-Timestamp");
            String nonce = httpRequest.getHeader("Wechatpay-Nonce");
            String serial = httpRequest.getHeader("Wechatpay-Serial");

            log.info("微信支付回调签名信息: signature={}, timestamp={}, nonce={}, serial={}", 
                    signature, timestamp, nonce, serial);

            // 3. 验证签名
            if (!paymentService.verifyWxPaySignature(signature, timestamp, nonce, body)) {
                log.error("微信支付回调签名验证失败");
                response.put("code", "FAIL");
                response.put("message", "签名验证失败");
                return response;
            }

            // 4. 解析回调数据
            ObjectMapper objectMapper = new ObjectMapper();
            WxPayCallbackRequest callbackRequest = objectMapper.readValue(body, WxPayCallbackRequest.class);

            // 5. 检查通知类型
            if (!"TRANSACTION.SUCCESS".equals(callbackRequest.getEvent_type())) {
                log.info("非支付成功通知，忽略: eventType={}", callbackRequest.getEvent_type());
                response.put("code", "SUCCESS");
                response.put("message", "成功");
                return response;
            }

            // 6. 解密回调数据
            WxPayCallbackRequest.Resource resource = callbackRequest.getResource();
            String decryptedData = paymentService.decryptCallbackData(
                    resource.getCiphertext(),
                    resource.getNonce(),
                    resource.getAssociated_data()
            );

            if (decryptedData == null) {
                log.error("微信支付回调数据解密失败");
                response.put("code", "FAIL");
                response.put("message", "数据解密失败");
                return response;
            }

            log.info("解密后的支付数据: {}", decryptedData);

            // 7. 解析解密后的数据
            JsonNode paymentData = objectMapper.readTree(decryptedData);
            String tradeState = paymentData.get("trade_state").asText();
            
            // 只处理支付成功的通知
            if (!"SUCCESS".equals(tradeState)) {
                log.info("交易状态非成功，忽略: tradeState={}", tradeState);
                response.put("code", "SUCCESS");
                response.put("message", "成功");
                return response;
            }

            String orderNo = paymentData.get("out_trade_no").asText();
            String transactionId = paymentData.get("transaction_id").asText();
            String payerOpenid = paymentData.get("payer").get("openid").asText();

            log.info("支付成功: orderNo={}, transactionId={}, payerOpenid={}", 
                    orderNo, transactionId, payerOpenid);

            // 8. 处理支付成功逻辑
            boolean success = paymentService.handlePaymentCallback(orderNo, transactionId, payerOpenid);
            
            if (success) {
                log.info("支付回调处理成功: orderNo={}", orderNo);
                response.put("code", "SUCCESS");
                response.put("message", "成功");
            } else {
                log.error("支付回调处理失败: orderNo={}", orderNo);
                response.put("code", "FAIL");
                response.put("message", "处理失败");
            }

        } catch (Exception e) {
            log.error("处理微信支付回调异常", e);
            response.put("code", "FAIL");
            response.put("message", "系统异常: " + e.getMessage());
        }

        return response;
    }
}
