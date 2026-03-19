package com.oralstar.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oralstar.client.WxSubscribeMessageClient;
import com.oralstar.dto.NotificationSendRequest;
import com.oralstar.dto.NotificationSendResponse;
import com.oralstar.entity.NotificationRecord;
import com.oralstar.mapper.NotificationRecordMapper;
import com.oralstar.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 通知服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRecordMapper notificationRecordMapper;
    private final WxSubscribeMessageClient wxSubscribeMessageClient;
    private final ObjectMapper objectMapper;

    /**
     * 同一用户同一类型通知24小时内最大发送次数
     */
    private static final int MAX_SEND_COUNT_PER_DAY = 3;

    @Override
    @Transactional
    public NotificationSendResponse sendNotification(NotificationSendRequest request) {
        String userOpenid = request.getUserId();
        String notificationType = request.getType();
        Map<String, Object> templateData = request.getTemplateData();

        // 参数校验
        if (userOpenid == null || userOpenid.isEmpty()) {
            return NotificationSendResponse.fail("用户ID不能为空");
        }
        if (notificationType == null || notificationType.isEmpty()) {
            return NotificationSendResponse.fail("通知类型不能为空");
        }

        // 检查发送频率限制
        if (isRateLimited(userOpenid, notificationType)) {
            log.warn("通知发送频率超限: userOpenid={}, type={}", userOpenid, notificationType);
            return NotificationSendResponse.fail("发送频率超限，请稍后再试");
        }

        // 创建通知记录
        NotificationRecord record = createNotificationRecord(userOpenid, notificationType, templateData);
        notificationRecordMapper.insert(record);

        // 调用微信订阅消息API发送
        WxSubscribeMessageClient.SendResult result = wxSubscribeMessageClient.sendSubscribeMessage(
                userOpenid, notificationType, templateData);

        // 更新发送状态
        if (result.isSuccess()) {
            record.setStatus(NotificationRecord.STATUS_SENT);
            record.setSentAt(LocalDateTime.now());
            notificationRecordMapper.updateById(record);
            return NotificationSendResponse.success(result.getMessageId());
        } else {
            record.setStatus(NotificationRecord.STATUS_FAILED);
            record.setErrorMessage(result.getErrorMessage());
            notificationRecordMapper.updateById(record);
            return NotificationSendResponse.fail(result.getErrorMessage());
        }
    }

    @Override
    public NotificationSendResponse sendCheckinRemind(String userOpenid, String childName) {
        Map<String, Object> templateData = new HashMap<>();
        templateData.put("thing1", childName + "的练习时间到啦");
        templateData.put("thing2", "每天坚持练习，进步看得见");
        templateData.put("time3", LocalDateTime.now().toString());

        NotificationSendRequest request = new NotificationSendRequest();
        request.setUserId(userOpenid);
        request.setType(NotificationRecord.TYPE_CHECKIN_REMIND);
        request.setTemplateData(templateData);

        return sendNotification(request);
    }

    @Override
    public NotificationSendResponse sendCheckinReward(String userOpenid, int consecutiveDays, int rewardDays) {
        Map<String, Object> templateData = new HashMap<>();
        templateData.put("thing1", "连续打卡奖励");
        templateData.put("thing2", String.format("恭喜您连续打卡%d天，获得%d天VIP奖励", consecutiveDays, rewardDays));
        templateData.put("time3", LocalDateTime.now().toString());

        NotificationSendRequest request = new NotificationSendRequest();
        request.setUserId(userOpenid);
        request.setType(NotificationRecord.TYPE_MILESTONE);
        request.setTemplateData(templateData);

        return sendNotification(request);
    }

    @Override
    public NotificationSendResponse sendVipExpireRemind(String userOpenid, int expireDays) {
        Map<String, Object> templateData = new HashMap<>();
        templateData.put("thing1", "会员即将到期提醒");
        templateData.put("thing2", String.format("您的VIP会员将在%d天后到期，续费享更多优惠", expireDays));
        templateData.put("time3", LocalDateTime.now().toString());

        NotificationSendRequest request = new NotificationSendRequest();
        request.setUserId(userOpenid);
        request.setType(NotificationRecord.TYPE_VIP_EXPIRE);
        request.setTemplateData(templateData);

        return sendNotification(request);
    }

    @Override
    public NotificationSendResponse sendInviteSuccess(String userOpenid, String inviteeName, int rewardDays) {
        Map<String, Object> templateData = new HashMap<>();
        templateData.put("thing1", "邀请成功通知");
        templateData.put("thing2", String.format("您成功邀请了%s，获得%d天VIP奖励", inviteeName, rewardDays));
        templateData.put("time3", LocalDateTime.now().toString());

        NotificationSendRequest request = new NotificationSendRequest();
        request.setUserId(userOpenid);
        request.setType(NotificationRecord.TYPE_INVITE_SUCCESS);
        request.setTemplateData(templateData);

        return sendNotification(request);
    }

    @Override
    public NotificationSendResponse sendTrialExpireRemind(String userOpenid, int expireDays) {
        Map<String, Object> templateData = new HashMap<>();
        templateData.put("thing1", "试用期即将结束");
        templateData.put("thing2", String.format("您的试用期将在%d天后结束，升级VIP继续享受全部功能", expireDays));
        templateData.put("time3", LocalDateTime.now().toString());

        NotificationSendRequest request = new NotificationSendRequest();
        request.setUserId(userOpenid);
        request.setType(NotificationRecord.TYPE_TRIAL_EXPIRE);
        request.setTemplateData(templateData);

        return sendNotification(request);
    }

    /**
     * 检查是否超过发送频率限制
     */
    private boolean isRateLimited(String userOpenid, String notificationType) {
        LocalDateTime startTime = LocalDateTime.now().minusHours(24);
        int count = notificationRecordMapper.countSentNotifications(userOpenid, notificationType, startTime);
        return count >= MAX_SEND_COUNT_PER_DAY;
    }

    /**
     * 创建通知记录
     */
    private NotificationRecord createNotificationRecord(String userOpenid, String notificationType, 
                                                         Map<String, Object> templateData) {
        NotificationRecord record = new NotificationRecord();
        record.setUserOpenid(userOpenid);
        record.setNotificationType(notificationType);
        record.setStatus(NotificationRecord.STATUS_PENDING);
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());

        // 序列化模板数据为JSON
        if (templateData != null) {
            try {
                record.setContent(objectMapper.writeValueAsString(templateData));
            } catch (JsonProcessingException e) {
                log.error("序列化模板数据失败", e);
            }
        }

        return record;
    }
}
