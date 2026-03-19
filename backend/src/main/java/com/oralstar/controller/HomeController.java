package com.oralstar.controller;

import com.oralstar.common.Result;
import com.oralstar.dto.ChildHomeResponse;
import com.oralstar.dto.ParentHomeResponse;
import com.oralstar.service.HomeService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/home")
@RequiredArgsConstructor
public class HomeController {

    private final HomeService homeService;

    /**
     * 获取家长首页数据
     * GET /api/v1/home/parent
     * 
     * @param childId 孩子ID（可选，不传则使用当前激活孩子）
     * @param request HTTP请求
     * @return 家长首页响应
     */
    @GetMapping("/parent")
    public Result<ParentHomeResponse> getParentHomeData(
            @RequestParam(required = false) Long childId,
            HttpServletRequest request) {
        
        // 从请求属性中获取用户openid（由JWT拦截器设置）
        String userOpenid = (String) request.getAttribute("userOpenid");
        
        if (userOpenid == null || userOpenid.isEmpty()) {
            return Result.error(401, "请先登录");
        }
        
        log.info("获取家长首页数据: userOpenid={}, childId={}", userOpenid, childId);
        
        try {
            ParentHomeResponse response = homeService.getParentHomeData(userOpenid, childId);
            return Result.success(response);
        } catch (Exception e) {
            log.error("获取家长首页数据失败", e);
            return Result.error(500, "系统错误，请稍后重试");
        }
    }

    /**
     * 获取孩子首页数据（星球首页）
     * GET /api/v1/home/child
     * 
     * @param childId 孩子ID（可选，不传则使用当前激活孩子）
     * @param request HTTP请求
     * @return 孩子首页响应
     */
    @GetMapping("/child")
    public Result<ChildHomeResponse> getChildHomeData(
            @RequestParam(required = false) Long childId,
            HttpServletRequest request) {
        
        // 从请求属性中获取用户openid（由JWT拦截器设置）
        String userOpenid = (String) request.getAttribute("userOpenid");
        
        if (userOpenid == null || userOpenid.isEmpty()) {
            return Result.error(401, "请先登录");
        }
        
        log.info("获取孩子首页数据: userOpenid={}, childId={}", userOpenid, childId);
        
        try {
            ChildHomeResponse response = homeService.getChildHomeData(userOpenid, childId);
            return Result.success(response);
        } catch (Exception e) {
            log.error("获取孩子首页数据失败", e);
            return Result.error(500, "系统错误，请稍后重试");
        }
    }
}
