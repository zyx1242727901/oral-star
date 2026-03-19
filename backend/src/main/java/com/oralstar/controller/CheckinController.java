package com.oralstar.controller;

import com.oralstar.common.ApiResponse;
import com.oralstar.dto.MakeupCheckinRequest;
import com.oralstar.dto.MakeupCheckinResponse;
import com.oralstar.service.CheckinService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 打卡控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/checkin")
@RequiredArgsConstructor
public class CheckinController {

    private final CheckinService checkinService;

    /**
     * 使用补签卡补签
     * POST /api/v1/checkin/makeup
     * 
     * @param request 补签请求
     * @param httpRequest HTTP请求
     * @return 补签结果
     */
    @PostMapping("/makeup")
    public ApiResponse<MakeupCheckinResponse> makeupCheckin(
            @Valid @RequestBody MakeupCheckinRequest request,
            HttpServletRequest httpRequest) {
        
        // 从请求属性中获取用户openid（由JWT拦截器设置）
        String userOpenid = (String) httpRequest.getAttribute("userOpenid");
        if (userOpenid == null || userOpenid.isEmpty()) {
            return ApiResponse.error(401, "请先登录");
        }

        try {
            MakeupCheckinResponse response = checkinService.makeupCheckin(userOpenid, request);
            return ApiResponse.success(response);
        } catch (IllegalArgumentException e) {
            log.warn("补签参数错误: {}", e.getMessage());
            return ApiResponse.error(400, e.getMessage());
        } catch (IllegalStateException e) {
            log.warn("补签状态错误: {}", e.getMessage());
            return ApiResponse.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("补签失败", e);
            return ApiResponse.error(500, "补签失败");
        }
    }

    /**
     * 获取补签卡状态
     * GET /api/v1/checkin/makeup-card-status
     * 
     * @param httpRequest HTTP请求
     * @return 补签卡状态
     */
    @GetMapping("/makeup-card-status")
    public ApiResponse<MakeupCardStatusResponse> getMakeupCardStatus(HttpServletRequest httpRequest) {
        // 从请求属性中获取用户openid（由JWT拦截器设置）
        String userOpenid = (String) httpRequest.getAttribute("userOpenid");
        if (userOpenid == null || userOpenid.isEmpty()) {
            return ApiResponse.error(401, "请先登录");
        }

        try {
            boolean hasCard = checkinService.hasValidMakeupCard(userOpenid);
            int cardCount = checkinService.getValidMakeupCardCount(userOpenid);
            
            MakeupCardStatusResponse response = MakeupCardStatusResponse.builder()
                    .hasValidCard(hasCard)
                    .validCardCount(cardCount)
                    .build();
            
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("获取补签卡状态失败", e);
            return ApiResponse.error(500, "获取补签卡状态失败");
        }
    }

    /**
     * 补签卡状态响应（内部类）
     */
    @lombok.Data
    @lombok.Builder
    public static class MakeupCardStatusResponse {
        /**
         * 是否有可用补签卡
         */
        private Boolean hasValidCard;
        
        /**
         * 可用补签卡数量
         */
        private Integer validCardCount;
    }
}
