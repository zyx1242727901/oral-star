package com.oralstar.service;

import com.oralstar.dto.LoginRequest;
import com.oralstar.dto.LoginResponse;
import com.oralstar.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 微信登录
     *
     * @param request 登录请求
     * @return 登录响应
     */
    LoginResponse login(LoginRequest request);

    /**
     * 根据openid获取用户
     *
     * @param openid 用户openid
     * @return 用户信息
     */
    User getUserByOpenid(String openid);

    /**
     * 检查用户是否存在
     *
     * @param openid 用户openid
     * @return 是否存在
     */
    boolean existsByOpenid(String openid);
}
