package com.oralstar.controller;

import com.oralstar.common.ApiResponse;
import com.oralstar.dto.CreateChildRequest;
import com.oralstar.dto.ChildResponse;
import com.oralstar.dto.ChildListResponse;
import com.oralstar.dto.DeleteChildResponse;
import com.oralstar.dto.UpdateChildRequest;
import com.oralstar.dto.UpdateChildResponse;
import com.oralstar.service.ChildService;
import com.oralstar.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 孩子档案控制器
 * 处理孩子档案相关的API请求
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/child")
@RequiredArgsConstructor
public class ChildController {

    private final ChildService childService;
    private final JwtUtil jwtUtil;

    /**
     * 创建孩子档案
     * POST /api/v1/child/create
     *
     * @param request 创建请求
     * @param httpRequest HTTP请求，用于获取token
     * @return 创建的孩子档案信息
     */
    @PostMapping("/create")
    public ApiResponse<ChildResponse> createChild(
            @Valid @RequestBody CreateChildRequest request,
            HttpServletRequest httpRequest) {
        
        String userOpenid = getUserOpenidFromRequest(httpRequest);
        log.info("创建孩子档案请求: userOpenid={}, name={}, grade={}", 
                userOpenid, request.getName(), request.getGrade());
        
        ChildResponse response = childService.createChild(userOpenid, request);
        
        log.info("创建孩子档案成功: childId={}", response.getChildId());
        return ApiResponse.success(response);
    }

    /**
     * 获取孩子列表
     * GET /api/v1/child/list
     *
     * @param httpRequest HTTP请求，用于获取token
     * @return 孩子列表（包含最大孩子数限制）
     */
    @GetMapping("/list")
    public ApiResponse<ChildListResponse> getChildList(HttpServletRequest httpRequest) {
        String userOpenid = getUserOpenidFromRequest(httpRequest);
        log.info("获取孩子列表请求: userOpenid={}", userOpenid);
        
        List<ChildResponse> children = childService.getChildList(userOpenid);
        // 最大孩子数限制为3
        ChildListResponse response = ChildListResponse.of(children, 3);
        
        return ApiResponse.success(response);
    }

    /**
     * 获取当前激活的孩子
     * GET /api/v1/child/active
     *
     * @param httpRequest HTTP请求，用于获取token
     * @return 当前激活的孩子信息
     */
    @GetMapping("/active")
    public ApiResponse<ChildResponse> getActiveChild(HttpServletRequest httpRequest) {
        String userOpenid = getUserOpenidFromRequest(httpRequest);
        log.info("获取当前激活孩子请求: userOpenid={}", userOpenid);
        
        ChildResponse child = childService.getActiveChild(userOpenid);
        
        return ApiResponse.success(child);
    }

    /**
     * 切换激活孩子
     * POST /api/v1/child/switch/{childId}
     *
     * @param childId 要激活的孩子ID
     * @param httpRequest HTTP请求，用于获取token
     * @return 切换后的孩子信息
     */
    @PostMapping("/switch/{childId}")
    public ApiResponse<ChildResponse> switchActiveChild(
            @PathVariable Long childId,
            HttpServletRequest httpRequest) {
        
        String userOpenid = getUserOpenidFromRequest(httpRequest);
        log.info("切换激活孩子请求: userOpenid={}, childId={}", userOpenid, childId);
        
        ChildResponse response = childService.switchActiveChild(userOpenid, childId);
        
        log.info("切换激活孩子成功: childId={}", childId);
        return ApiResponse.success(response);
    }

    /**
     * 更新孩子信息（旧接口，保留兼容）
     * PUT /api/v1/child/{childId}
     *
     * @param childId 孩子ID
     * @param name 新姓名（可选）
     * @param grade 新年级（可选）
     * @param avatarId 新头像（可选）
     * @param dailyTarget 新每日目标（可选）
     * @param httpRequest HTTP请求，用于获取token
     * @return 更新后的孩子信息
     */
    @PutMapping("/{childId}")
    public ApiResponse<ChildResponse> updateChild(
            @PathVariable Long childId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer grade,
            @RequestParam(required = false) Integer avatarId,
            @RequestParam(required = false) Integer dailyTarget,
            HttpServletRequest httpRequest) {
        
        String userOpenid = getUserOpenidFromRequest(httpRequest);
        log.info("更新孩子信息请求: userOpenid={}, childId={}", userOpenid, childId);
        
        ChildResponse response = childService.updateChild(userOpenid, childId, name, grade, avatarId, dailyTarget);
        
        log.info("更新孩子信息成功: childId={}", childId);
        return ApiResponse.success(response);
    }

    /**
     * 更新孩子信息（新接口，支持返回gradeChanged标记）
     * PUT /api/v1/child/update
     *
     * @param request 更新请求
     * @param httpRequest HTTP请求，用于获取token
     * @return 更新后的孩子信息，包含gradeChanged标记
     */
    @PutMapping("/update")
    public ApiResponse<UpdateChildResponse> updateChildWithGradeChanged(
            @Valid @RequestBody UpdateChildRequest request,
            HttpServletRequest httpRequest) {
        
        String userOpenid = getUserOpenidFromRequest(httpRequest);
        log.info("更新孩子信息请求(新接口): userOpenid={}, childId={}", userOpenid, request.getChildId());
        
        UpdateChildResponse response = childService.updateChildWithRequest(userOpenid, request);
        
        log.info("更新孩子信息成功: childId={}, gradeChanged={}", request.getChildId(), response.getGradeChanged());
        return ApiResponse.success(response);
    }

    /**
     * 删除孩子档案
     * DELETE /api/v1/child/{childId}
     *
     * @param childId 要删除的孩子ID
     * @param httpRequest HTTP请求，用于获取token
     * @return 删除结果，包含切换到的新激活孩子ID（如果删除的是当前激活孩子）
     */
    @DeleteMapping("/{childId}")
    public ApiResponse<DeleteChildResponse> deleteChild(
            @PathVariable Long childId,
            HttpServletRequest httpRequest) {
        
        String userOpenid = getUserOpenidFromRequest(httpRequest);
        log.info("删除孩子档案请求: userOpenid={}, childId={}", userOpenid, childId);
        
        DeleteChildResponse response = childService.deleteChild(userOpenid, childId);
        
        log.info("删除孩子档案成功: childId={}, switchedChildId={}", childId, response.getSwitchedChildId());
        return ApiResponse.success(response);
    }

    /**
     * 从HTTP请求中获取用户openid
     * 通过解析Authorization头中的JWT token获取
     */
    private String getUserOpenidFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new com.oralstar.exception.BusinessException(401, "请先登录");
        }
        
        String token = authHeader.substring(7);
        String openid = jwtUtil.getOpenidFromToken(token);
        if (openid == null) {
            throw new com.oralstar.exception.BusinessException(401, "登录已过期，请重新登录");
        }
        
        return openid;
    }
}
