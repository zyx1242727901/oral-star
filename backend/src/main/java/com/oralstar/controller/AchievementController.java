
package com.oralstar.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oralstar.common.ApiResponse;
import com.oralstar.dto.AchievementListResponse;
import com.oralstar.entity.Child;
import com.oralstar.mapper.ChildMapper;
import com.oralstar.service.AchievementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 成就勋章控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/achievement")
@RequiredArgsConstructor
public class AchievementController {

    private final AchievementService achievementService;
    private final ChildMapper childMapper;

    /**
     * 获取成就列表
     * 
     * @param childId 孩子ID（可选，不传则使用当前激活孩子）
     * @param request HTTP请求
     * @return 成就列表响应
     */
    @GetMapping("/list")
    public ApiResponse<AchievementListResponse> getAchievementList(
            @RequestParam(required = false) Long childId,
            HttpServletRequest request) {
        
        // 从请求属性获取用户openid（由JWT拦截器设置）
        String userOpenid = (String) request.getAttribute("userOpenid");
        if (userOpenid == null || userOpenid.isEmpty()) {
            return ApiResponse.error(401, "请先登录");
        }
        
        // 获取孩子ID
        Long targetChildId = getTargetChildId(userOpenid, childId);
        if (targetChildId == null) {
            // 无孩子档案，返回空数据
            AchievementListResponse emptyResponse = new AchievementListResponse();
            emptyResponse.setAchievements(new java.util.ArrayList<>());
            emptyResponse.setUnlockedCount(0);
            emptyResponse.setTotalCount(12);
            emptyResponse.setNextAchievement(null);
            return ApiResponse.success(emptyResponse);
        }
        
        AchievementListResponse response = achievementService.getAchievementList(targetChildId);
        return ApiResponse.success(response);
    }
    
    /**
     * 获取目标孩子ID
     */
    private Long getTargetChildId(String userOpenid, Long childId) {
        if (childId != null) {
            // 验证孩子是否属于该用户
            Child child = childMapper.selectById(childId);
            if (child != null && userOpenid.equals(child.getUserOpenid())) {
                return childId;
            }
        }
        
        // 获取当前激活的孩子
        LambdaQueryWrapper<Child> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Child::getUserOpenid, userOpenid)
               .eq(Child::getIsActive, true)
               .last("LIMIT 1");
        Child activeChild = childMapper.selectOne(wrapper);
        
        if (activeChild != null) {
            return activeChild.getId();
        }
        
        // 没有激活的孩子，获取第一个孩子
        LambdaQueryWrapper<Child> firstWrapper = new LambdaQueryWrapper<>();
        firstWrapper.eq(Child::getUserOpenid, userOpenid)
                    .orderByAsc(Child::getCreatedAt)
                    .last("LIMIT 1");
        Child firstChild = childMapper.selectOne(firstWrapper);
        
        return firstChild != null ? firstChild.getId() : null;
    }
}
