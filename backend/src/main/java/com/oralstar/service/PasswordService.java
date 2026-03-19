package com.oralstar.service;

import com.oralstar.dto.PasswordVerifyResponse;

/**
 * 密码服务接口
 * 处理家长模式密码的设置、验证和重置
 */
public interface PasswordService {

    /**
     * 设置密码
     *
     * @param userOpenid 用户openid
     * @param password   密码（4-6位数字）
     * @return 是否设置成功
     */
    boolean setPassword(String userOpenid, String password);

    /**
     * 验证密码
     *
     * @param userOpenid 用户openid
     * @param password   密码
     * @return 验证结果
     */
    PasswordVerifyResponse verifyPassword(String userOpenid, String password);

    /**
     * 重置密码（需微信身份验证，此处已通过JWT验证）
     *
     * @param userOpenid  用户openid
     * @param newPassword 新密码（4-6位数字）
     * @return 是否重置成功
     */
    boolean resetPassword(String userOpenid, String newPassword);

    /**
     * 检查用户是否已设置密码
     *
     * @param userOpenid 用户openid
     * @return 是否已设置密码
     */
    boolean hasPassword(String userOpenid);
}
