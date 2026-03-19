package com.oralstar.service;

import com.oralstar.dto.ChildHomeResponse;
import com.oralstar.dto.ParentHomeResponse;

/**
 * 首页服务接口
 */
public interface HomeService {

    /**
     * 获取家长首页数据
     * 
     * @param userOpenid 用户openid
     * @param childId 孩子ID（可选，不传则使用当前激活孩子）
     * @return 家长首页响应
     */
    ParentHomeResponse getParentHomeData(String userOpenid, Long childId);

    /**
     * 获取孩子首页数据（星球首页）
     * 
     * @param userOpenid 用户openid
     * @param childId 孩子ID（可选，不传则使用当前激活孩子）
     * @return 孩子首页响应
     */
    ChildHomeResponse getChildHomeData(String userOpenid, Long childId);
}
