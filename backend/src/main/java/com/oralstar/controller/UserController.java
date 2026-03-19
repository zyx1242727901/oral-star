package com.oralstar.controller;

import com.oralstar.common.ApiResponse;
import com.oralstar.dto.LoginRequest;
import com.oralstar.dto.LoginResponse;
import com.oralstar.dto.PasswordSetRequest;
import com.oralstar.dto.PasswordVerifyRequest;
import com.oralstar.dto.PasswordVerifyResponse;
import com.oralstar.dto.PasswordResetRequest;
import com.oralstar.exception.BusinessException;
import com.oralstar.service.PasswordService;
import com.oralstar.service.UserService;
import com.oralstar.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 用户控制器
 * 处理用户相关的API请求
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final PasswordService passwordService;
    private final JwtUtil jwtUtil;

    /**
     * 微信登录接口
     * POST /api/v1/user/login
     *
     * @param request 登录请求，包含微信code
     * @return 登录响应，包含token和用户信息
     */
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("用户登录请求: code={}", request.getCode().substring(0, Math.min(6, request.getCode().length())) + "***");
        
        LoginResponse response = userService.login(request);
        
        log.info("用户登录成功: isNewUser={}, hasChild={}", response.getIsNewUser(), response.getHasChild());
        return ApiResponse.success(response);
    }

    /**
     * 设置密码
     * POST /api/v1/user/password/set
     *
     * @param request 设置密码请求
     * @param httpRequest HTTP请求，用于获取token
     * @return 设置结果
     */
    @PostMapping("/password/set")
    public ApiResponse<Map<String, Boolean>> setPassword(
            @Valid @RequestBody PasswordSetRequest request,
            HttpServletRequest httpRequest) {
        
        String userOpenid = getUserOpenidFromRequest(httpRequest);
        log.info("设置密码请求: userOpenid={}", userOpenid);
        
        boolean success = passwordService.setPassword(userOpenid, request.getPassword());
        
        log.info("设置密码成功: userOpenid={}", userOpenid);
        return ApiResponse.success(Map.of("success", success));
    }

    /**
     * 验证密码
     * POST /api/v1/user/password/verify
     *
     * @param request 验证密码请求
     * @param httpRequest HTTP请求，用于获取token
     * @return 验证结果
     */
    @PostMapping("/password/verify")
    public ApiResponse<PasswordVerifyResponse> verifyPassword(
            @Valid @RequestBody PasswordVerifyRequest request,
            HttpServletRequest httpRequest) {
        
        String userOpenid = getUserOpenidFromRequest(httpRequest);
        log.info("验证密码请求: userOpenid={}", userOpenid);
        
        PasswordVerifyResponse response = passwordService.verifyPassword(userOpenid, request.getPassword());
        
        log.info("验证密码结果: userOpenid={}, verified={}", userOpenid, response.getVerified());
        return ApiResponse.success(response);
    }

    /**
     * 重置密码
     * POST /api/v1/user/password/reset
     * 需要微信身份验证（通过JWT token验证）
     *
     * @param request 重置密码请求
     * @param httpRequest HTTP请求，用于获取token
     * @return 重置结果
     */
    @PostMapping("/password/reset")
    public ApiResponse<Map<String, Boolean>> resetPassword(
            @Valid @RequestBody PasswordResetRequest request,
            HttpServletRequest httpRequest) {
        
        String userOpenid = getUserOpenidFromRequest(httpRequest);
        log.info("重置密码请求: userOpenid={}", userOpenid);
        
        boolean success = passwordService.resetPassword(userOpenid, request.getNewPassword());
        
        log.info("重置密码成功: userOpenid={}", userOpenid);
        return ApiResponse.success(Map.of("success", success));
    }

    /**
     * 从HTTP请求中获取用户openid
     * 通过解析Authorization头中的JWT token获取
     */
    private String getUserOpenidFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BusinessException(401, "请先登录");
        }
        
        String token = authHeader.substring(7);
        String openid = jwtUtil.getOpenidFromToken(token);
        if (openid == null) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        }
        
        return openid;
    }
}
