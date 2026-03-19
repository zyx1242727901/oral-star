package com.oralstar.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 邀请统计响应DTO
 */
@Data
@Builder
public class InviteStatsResponse {

    /**
     * 用户专属邀请码
     */
    private String inviteCode;

    /**
     * 邀请链接
     */
    private String inviteLink;

    /**
     * 已邀请人数
     */
    private Integer invitedCount;

    /**
     * 已获得奖励天数
     */
    private Integer rewardDays;
}
