package com.oralstar.service;

import com.oralstar.dto.BindInviteRequest;
import com.oralstar.dto.InviteStatsResponse;

/**
 * 邀请服务接口
 */
public interface InviteService {

    /**
     * 绑定邀请关系
     * 
     * @param userOpenid 被邀请人openid
     * @param request 绑定邀请请求
     */
    void bindInvite(String userOpenid, BindInviteRequest request);

    /**
     * 获取邀请统计
     * 
     * @param userOpenid 用户openid
     * @return 邀请统计信息
     */
    InviteStatsResponse getInviteStats(String userOpenid);

    /**
     * 生成用户邀请码（如果不存在）
     * 
     * @param userOpenid 用户openid
     * @return 邀请码
     */
    String generateInviteCode(String userOpenid);
}
