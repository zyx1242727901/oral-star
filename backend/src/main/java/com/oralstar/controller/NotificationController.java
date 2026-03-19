package com.oralstar.controller;

import com.oralstar.dto.NotificationSendRequest;
import com.oralstar.dto.NotificationSendResponse;
import com.oralstar.exception.BusinessException;
import com.oralstar.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 通知控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 发送通知
     * POST /api/v1/notification/send
     *
     * @param request 通知发送请求
     * @return 发送结果
     */
    @PostMapping("/send")
    public ResponseEntity<NotificationSendResponse> sendNotification(@RequestBody NotificationSendRequest request) {
        // 参数校验
        if (request.getUserId() == null || request.getUserId().isEmpty()) {
            throw new BusinessException(400, "参数错误：用户ID不能为空");
        }
        if (request.getType() == null || request.getType().isEmpty()) {
            throw new BusinessException(400, "参数错误：通知类型不能为空");
        }

        log.info("发送通知请求: userId={}, type={}", request.getUserId(), request.getType());

        NotificationSendResponse response = notificationService.sendNotification(request);

        return ResponseEntity.ok(response);
    }

    /**
     * 发送打卡提醒
     * POST /api/v1/notification/checkin-remind
     *
     * @param userOpenid 用户openid
     * @param childName 孩子姓名
     * @return 发送结果
     */
    @PostMapping("/checkin-remind")
    public ResponseEntity<NotificationSendResponse> sendCheckinRemind(
            @RequestParam String userOpenid,
            @RequestParam String childName) {
        
        if (userOpenid == null || userOpenid.isEmpty()) {
            throw new BusinessException(400, "参数错误：用户ID不能为空");
        }

        log.info("发送打卡提醒: userOpenid={}, childName={}", userOpenid, childName);

        NotificationSendResponse response = notificationService.sendCheckinRemind(userOpenid, childName);

        return ResponseEntity.ok(response);
    }

    /**
     * 发送邀请成功通知
     * POST /api/v1/notification/invite-success
     *
     * @param userOpenid 用户openid
     * @param inviteeName 被邀请人昵称
     * @param rewardDays 奖励天数
     * @return 发送结果
     */
    @PostMapping("/invite-success")
    public ResponseEntity<NotificationSendResponse> sendInviteSuccess(
            @RequestParam String userOpenid,
            @RequestParam String inviteeName,
            @RequestParam(defaultValue = "3") int rewardDays) {
        
        if (userOpenid == null || userOpenid.isEmpty()) {
            throw new BusinessException(400, "参数错误：用户ID不能为空");
        }

        log.info("发送邀请成功通知: userOpenid={}, inviteeName={}, rewardDays={}", 
                userOpenid, inviteeName, rewardDays);

        NotificationSendResponse response = notificationService.sendInviteSuccess(userOpenid, inviteeName, rewardDays);

        return ResponseEntity.ok(response);
    }

    /**
     * 发送VIP到期提醒
     * POST /api/v1/notification/vip-expire
     *
     * @param userOpenid 用户openid
     * @param expireDays 剩余天数
     * @return 发送结果
     */
    @PostMapping("/vip-expire")
    public ResponseEntity<NotificationSendResponse> sendVipExpireRemind(
            @RequestParam String userOpenid,
            @RequestParam int expireDays) {
        
        if (userOpenid == null || userOpenid.isEmpty()) {
            throw new BusinessException(400, "参数错误：用户ID不能为空");
        }

        log.info("发送VIP到期提醒: userOpenid={}, expireDays={}", userOpenid, expireDays);

        NotificationSendResponse response = notificationService.sendVipExpireRemind(userOpenid, expireDays);

        return ResponseEntity.ok(response);
    }

    /**
     * 发送试用期到期提醒
     * POST /api/v1/notification/trial-expire
     *
     * @param userOpenid 用户openid
     * @param expireDays 剩余天数
     * @return 发送结果
     */
    @PostMapping("/trial-expire")
    public ResponseEntity<NotificationSendResponse> sendTrialExpireRemind(
            @RequestParam String userOpenid,
            @RequestParam int expireDays) {
        
        if (userOpenid == null || userOpenid.isEmpty()) {
            throw new BusinessException(400, "参数错误：用户ID不能为空");
        }

        log.info("发送试用期到期提醒: userOpenid={}, expireDays={}", userOpenid, expireDays);

        NotificationSendResponse response = notificationService.sendTrialExpireRemind(userOpenid, expireDays);

        return ResponseEntity.ok(response);
    }
}
