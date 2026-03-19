package com.oralstar.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 微信订阅消息客户端
 * 用于发送微信小程序订阅消息
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WxSubscribeMessageClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${wx.miniapp.appid:}")
    private String appId;

    @Value("${wx.miniapp.secret:}")
    private String appSecret;

    /**
     * 微信订阅消息发送接口URL
     */
    private static final String SEND_MESSAGE_URL = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=";

    /**
     * 获取access_token接口URL
     */
    private static final String GET_ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s";

    /**
     * 通知类型对应的模板ID映射
     * 实际使用时需要在微信公众平台申请模板并配置
     */
    private static final Map<String, String> TEMPLATE_ID_MAP = Map.of(
            "practice_complete", "your_template_id_1",
            "checkin_remind", "your_template_id_2",
            "milestone", "your_template_id_3",
            "trial_expire", "your_template_id_4",
            "weekly_report", "your_template_id_5",
            "invite_success", "your_template_id_6",
            "vip_expire", "your_template_id_7"
    );

    /**
     * 发送订阅消息
     *
     * @param openid 用户openid
     * @param notificationType 通知类型
     * @param templateData 模板数据
     * @return 发送结果，包含messageId或错误信息
     */
    public SendResult sendSubscribeMessage(String openid, String notificationType, Map<String, Object> templateData) {
        try {
            // 获取access_token
            String accessToken = getAccessToken();
            if (accessToken == null) {
                return SendResult.fail("获取access_token失败");
            }

            // 获取模板ID
            String templateId = TEMPLATE_ID_MAP.get(notificationType);
            if (templateId == null || templateId.startsWith("your_template_id")) {
                log.warn("通知类型 {} 的模板ID未配置", notificationType);
                return SendResult.fail("模板ID未配置");
            }

            // 构建请求体
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("touser", openid);
            requestBody.put("template_id", templateId);
            requestBody.put("page", "pages/index/index");
            requestBody.put("miniprogram_state", "formal");
            requestBody.put("lang", "zh_CN");

            // 构建模板数据
            ObjectNode dataNode = objectMapper.createObjectNode();
            if (templateData != null) {
                for (Map.Entry<String, Object> entry : templateData.entrySet()) {
                    ObjectNode valueNode = objectMapper.createObjectNode();
                    valueNode.put("value", String.valueOf(entry.getValue()));
                    dataNode.set(entry.getKey(), valueNode);
                }
            }
            requestBody.set("data", dataNode);

            // 发送请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);

            String url = SEND_MESSAGE_URL + accessToken;
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            // 解析响应
            JsonNode responseJson = objectMapper.readTree(response.getBody());
            int errcode = responseJson.path("errcode").asInt(0);
            String errmsg = responseJson.path("errmsg").asText("ok");

            if (errcode == 0) {
                String msgid = responseJson.path("msgid").asText("");
                log.info("订阅消息发送成功: openid={}, type={}, msgid={}", openid, notificationType, msgid);
                return SendResult.success(msgid);
            } else if (errcode == 43101) {
                // 用户未订阅该消息
                log.warn("用户未授权订阅消息: openid={}, type={}", openid, notificationType);
                return SendResult.fail("用户未授权");
            } else {
                log.error("订阅消息发送失败: openid={}, type={}, errcode={}, errmsg={}", 
                        openid, notificationType, errcode, errmsg);
                return SendResult.fail("发送失败: " + errmsg);
            }

        } catch (Exception e) {
            log.error("发送订阅消息异常: openid={}, type={}", openid, notificationType, e);
            return SendResult.fail("发送异常: " + e.getMessage());
        }
    }

    /**
     * 获取微信access_token
     * 注意：实际生产环境应该缓存access_token，避免频繁调用
     */
    private String getAccessToken() {
        try {
            if (appId == null || appId.isEmpty() || appSecret == null || appSecret.isEmpty()) {
                log.warn("微信小程序配置未设置");
                return null;
            }

            String url = String.format(GET_ACCESS_TOKEN_URL, appId, appSecret);
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            JsonNode responseJson = objectMapper.readTree(response.getBody());
            if (responseJson.has("access_token")) {
                return responseJson.get("access_token").asText();
            } else {
                log.error("获取access_token失败: {}", response.getBody());
                return null;
            }
        } catch (Exception e) {
            log.error("获取access_token异常", e);
            return null;
        }
    }

    /**
     * 发送结果
     */
    public static class SendResult {
        private final boolean success;
        private final String messageId;
        private final String errorMessage;

        private SendResult(boolean success, String messageId, String errorMessage) {
            this.success = success;
            this.messageId = messageId;
            this.errorMessage = errorMessage;
        }

        public static SendResult success(String messageId) {
            return new SendResult(true, messageId, null);
        }

        public static SendResult fail(String errorMessage) {
            return new SendResult(false, null, errorMessage);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessageId() {
            return messageId;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}
