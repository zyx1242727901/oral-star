package com.oralstar.controller;

import com.oralstar.common.ApiResponse;
import com.oralstar.dto.BindInviteRequest;
import com.oralstar.dto.InviteStatsResponse;
import com.oralstar.service.InviteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 邀请控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/invite")
@RequiredArgsConstructor
public class InviteController {

    private final InviteService inviteService;

    /**
     * 绑定邀请关系
     * POST /api/v1/invite/bind
     * 
     * @param request 绑定邀请请求
     * @param httpRequest HTTP请求
     * @return 绑定结果
     */
    @PostMapping("/bind")
    public ApiResponse<Void> bindInvite(
            @Valid @RequestBody BindInviteRequest request,
            HttpServletRequest httpRequest) {
        
        // 从请求属性中获取用户openid（由JWT拦截器设置）
        String userOpenid = (String) httpRequest.getAttribute("userOpenid");
        if (userOpenid == null || userOpenid.isEmpty()) {
            return ApiResponse.error(401, "请先登录");
        }

        try {
            inviteService.bindInvite(userOpenid, request);
            return ApiResponse.success(null);
        } catch (IllegalArgumentException e) {
            log.warn("绑定邀请参数错误: {}", e.getMessage());
            return ApiResponse.error(400, e.getMessage());
        } catch (IllegalStateException e) {
            log.warn("绑定邀请状态错误: {}", e.getMessage());
            return ApiResponse.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("绑定邀请失败", e);
            return ApiResponse.error(500, "绑定邀请失败");
        }
    }

    /**
     * 获取邀请统计
     * GET /api/v1/invite/stats
     * 
     * @param httpRequest HTTP请求
     * @return 邀请统计信息
     */
    @GetMapping("/stats")
    public ApiResponse<InviteStatsResponse> getInviteStats(HttpServletRequest httpRequest) {
        // 从请求属性中获取用户openid（由JWT拦截器设置）
        String userOpenid = (String) httpRequest.getAttribute("userOpenid");
        if (userOpenid == null || userOpenid.isEmpty()) {
            return ApiResponse.error(401, "请先登录");
        }

        try {
            InviteStatsResponse stats = inviteService.getInviteStats(userOpenid);
            return ApiResponse.success(stats);
        } catch (IllegalArgumentException e) {
            log.warn("获取邀请统计参数错误: {}", e.getMessage());
            return ApiResponse.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("获取邀请统计失败", e);
            return ApiResponse.error(500, "获取邀请统计失败");
        }
    }
}
