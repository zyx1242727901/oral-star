package com.oralstar.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * 微信API工具类
 * 用于调用微信小程序相关接口
 */
@Slf4j
@Component
public class WxApiUtil {

    @Value("${wechat.mini-program.app-id}")
    private String appId;

    @Value("${wechat.mini-program.app-secret}")
    private String appSecret;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    /**
     * 微信登录接口地址
     */
    private static final String WX_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";

    public WxApiUtil() {
        this.webClient = WebClient.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 通过code换取openid和session_key
     *
     * @param code 微信登录code
     * @return 微信登录结果
     */
    public WxLoginResult code2Session(String code) {
        String url = String.format("%s?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                WX_LOGIN_URL, appId, appSecret, code);

        try {
            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(10))
                    .onErrorResume(e -> {
                        log.error("调用微信登录接口失败: {}", e.getMessage());
                        return Mono.empty();
                    })
                    .block();

            if (response == null) {
                log.error("微信登录接口返回空响应");
                return WxLoginResult.error(-1, "服务暂时不可用，请重试");
            }

            JsonNode jsonNode = objectMapper.readTree(response);

            // 检查是否有错误
            if (jsonNode.has("errcode") && jsonNode.get("errcode").asInt() != 0) {
                int errcode = jsonNode.get("errcode").asInt();
                String errmsg = jsonNode.has("errmsg") ? jsonNode.get("errmsg").asText() : "未知错误";
                log.error("微信登录失败: errcode={}, errmsg={}", errcode, errmsg);
                return WxLoginResult.error(errcode, "微信登录失败");
            }

            // 解析成功响应
            String openid = jsonNode.get("openid").asText();
            String sessionKey = jsonNode.get("session_key").asText();
            String unionid = jsonNode.has("unionid") ? jsonNode.get("unionid").asText() : null;

            return WxLoginResult.success(openid, sessionKey, unionid);

        } catch (Exception e) {
            log.error("解析微信登录响应失败: {}", e.getMessage(), e);
            return WxLoginResult.error(-1, "服务暂时不可用，请重试");
        }
    }

    /**
     * 微信登录结果
     */
    @Data
    public static class WxLoginResult {
        /**
         * 是否成功
         */
        private boolean success;

        /**
         * 错误码
         */
        private Integer errcode;

        /**
         * 错误信息
         */
        private String errmsg;

        /**
         * 用户openid
         */
        private String openid;

        /**
         * 会话密钥
         */
        private String sessionKey;

        /**
         * 用户unionid（可能为空）
         */
        private String unionid;

        /**
         * 创建成功结果
         */
        public static WxLoginResult success(String openid, String sessionKey, String unionid) {
            WxLoginResult result = new WxLoginResult();
            result.setSuccess(true);
            result.setOpenid(openid);
            result.setSessionKey(sessionKey);
            result.setUnionid(unionid);
            return result;
        }

        /**
         * 创建失败结果
         */
        public static WxLoginResult error(int errcode, String errmsg) {
            WxLoginResult result = new WxLoginResult();
            result.setSuccess(false);
            result.setErrcode(errcode);
            result.setErrmsg(errmsg);
            return result;
        }
    }
}
