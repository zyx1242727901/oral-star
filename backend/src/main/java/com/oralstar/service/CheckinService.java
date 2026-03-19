package com.oralstar.service;

import com.oralstar.dto.MakeupCheckinRequest;
import com.oralstar.dto.MakeupCheckinResponse;

/**
 * 打卡服务接口
 */
public interface CheckinService {

    /**
     * 使用补签卡补签
     * 
     * @param userOpenid 用户openid
     * @param request 补签请求
     * @return 补签响应
     */
    MakeupCheckinResponse makeupCheckin(String userOpenid, MakeupCheckinRequest request);

    /**
     * 检查用户是否有可用的补签卡
     * 
     * @param userOpenid 用户openid
     * @return 是否有可用补签卡
     */
    boolean hasValidMakeupCard(String userOpenid);

    /**
     * 获取用户可用补签卡数量
     * 
     * @param userOpenid 用户openid
     * @return 可用补签卡数量
     */
    int getValidMakeupCardCount(String userOpenid);
}
