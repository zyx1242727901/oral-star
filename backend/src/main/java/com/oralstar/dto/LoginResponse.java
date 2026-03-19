package com.oralstar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    /**
     * 是否新用户
     */
    private Boolean isNewUser;

    /**
     * JWT令牌
     */
    private String token;

    /**
     * 用户基础信息
     */
    private UserInfo userInfo;

    /**
     * 是否已创建孩子档案
     */
    private Boolean hasChild;

    /**
     * 冻结的孩子数量
     */
    private Integer frozenChildrenCount;

    /**
     * 用户基础信息内部类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        /**
         * 用户openid
         */
        private String openid;

        /**
         * 是否VIP
         */
        private Boolean isVip;

        /**
         * 是否已开始试用
         */
        private Boolean trialStarted;

        /**
         * 试用是否已过期
         */
        private Boolean trialExpired;

        /**
         * 用户专属邀请码
         */
        private String inviteCode;
    }
}
