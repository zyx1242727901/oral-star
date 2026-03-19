package com.oralstar.service;

import com.oralstar.dto.NotificationSendRequest;
import com.oralstar.dto.NotificationSendResponse;

/**
 * 通知服务接口
 */
public interface NotificationService {

    /**
     * 发送通知
     *
     * @param request 通知发送请求
     * @return 发送结果
     */
    NotificationSendResponse sendNotification(NotificationSendRequest request);

    /**
     * 发送打卡提醒通知
     *
     * @param userOpenid 用户openid
     * @param childName 孩子姓名
     * @return 发送结果
     */
    NotificationSendResponse sendCheckinRemind(String userOpenid, String childName);

    /**
     * 发送连续打卡奖励通知
     *
     * @param userOpenid 用户openid
     * @param consecutiveDays 连续打卡天数
     * @param rewardDays 奖励天数
     * @return 发送结果
     */
    NotificationSendResponse sendCheckinReward(String userOpenid, int consecutiveDays, int rewardDays);

    /**
     * 发送会员到期提醒通知
     *
     * @param userOpenid 用户openid
     * @param expireDays 剩余天数
     * @return 发送结果
     */
    NotificationSendResponse sendVipExpireRemind(String userOpenid, int expireDays);

    /**
     * 发送邀请成功通知
     *
     * @param userOpenid 用户openid
     * @param inviteeName 被邀请人昵称
     * @param rewardDays 奖励天数
     * @return 发送结果
     */
    NotificationSendResponse sendInviteSuccess(String userOpenid, String inviteeName, int rewardDays);

    /**
     * 发送试用期到期提醒
     *
     * @param userOpenid 用户openid
     * @param expireDays 剩余天数
     * @return 发送结果
     */
    NotificationSendResponse sendTrialExpireRemind(String userOpenid, int expireDays);
}
