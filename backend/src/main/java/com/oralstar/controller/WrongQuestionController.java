
package com.oralstar.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oralstar.common.ApiResponse;
import com.oralstar.dto.WrongQuestionListResponse;
import com.oralstar.entity.Child;
import com.oralstar.mapper.ChildMapper;
import com.oralstar.service.WrongQuestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 错题控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/wrong-question")
@RequiredArgsConstructor
public class WrongQuestionController {

    private final WrongQuestionService wrongQuestionService;
    private final ChildMapper childMapper;

    /**
     * 获取错题列表
     * 
     * @param childId 孩子ID（可选，不传则使用当前激活孩子）
     * @param questionType 题型筛选（可选，all表示全部）
     * @param page 页码（默认1）
     * @param pageSize 每页大小（默认20）
     * @param request HTTP请求
     * @return 错题列表响应
     */
    @GetMapping("/list")
    public ApiResponse<WrongQuestionListResponse> getWrongQuestionList(
            @RequestParam(required = false) Long childId,
            @RequestParam(required = false) String questionType,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize,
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
            WrongQuestionListResponse emptyResponse = new WrongQuestionListResponse();
            emptyResponse.setWrongQuestions(new java.util.ArrayList<>());
            emptyResponse.setTotal(0);
            emptyResponse.setPage(page);
            emptyResponse.setPageSize(pageSize);
            emptyResponse.setTotalPages(0);
            emptyResponse.setTypeStats(new java.util.ArrayList<>());
            return ApiResponse.success(emptyResponse);
        }
        
        WrongQuestionListResponse response = wrongQuestionService.getWrongQuestionList(
                targetChildId, questionType, page, pageSize);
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
