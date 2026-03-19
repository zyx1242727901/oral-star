package com.oralstar.service.impl;

import com.oralstar.dto.BindInviteRequest;
import com.oralstar.dto.InviteStatsResponse;
import com.oralstar.entity.InviteRecord;
import com.oralstar.entity.User;
import com.oralstar.mapper.InviteRecordMapper;
import com.oralstar.mapper.UserMapper;
import com.oralstar.service.InviteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

/**
 * 邀请服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InviteServiceImpl implements InviteService {

    private final UserMapper userMapper;
    private final InviteRecordMapper inviteRecordMapper;

    @Value("${app.invite.base-url:https://your-domain.com/invite}")
    private String inviteBaseUrl;

    /**
     * 邀请码字符集：大写字母和数字，排除容易混淆的字符（0, O, I, 1, L）
     */
    private static final String INVITE_CODE_CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int INVITE_CODE_LENGTH = 6;
    private static final int REWARD_DAYS_PER_INVITE = 7;

    private final SecureRandom random = new SecureRandom();

    @Override
    @Transactional
    public void bindInvite(String userOpenid, BindInviteRequest request) {
        String inviteCode = request.getInviteCode().toUpperCase();
        String deviceId = request.getDeviceId();

        // 1. 检查被邀请人是否已被邀请过
        InviteRecord existingRecord = inviteRecordMapper.selectByInviteeOpenid(userOpenid);
        if (existingRecord != null) {
            throw new IllegalStateException("您已被其他用户邀请");
        }

        // 2. 检查邀请码是否存在
        User inviter = userMapper.selectByInviteCode(inviteCode);
        if (inviter == null) {
            throw new IllegalArgumentException("邀请码无效");
        }

        // 3. 检查是否自己邀请自己
        if (inviter.getOpenid().equals(userOpenid)) {
            throw new IllegalArgumentException("不能邀请自己");
        }

        // 4. 检查同一设备是否已被邀请过
        if (deviceId != null && !deviceId.isEmpty()) {
            InviteRecord deviceRecord = inviteRecordMapper.selectByDeviceId(deviceId);
            if (deviceRecord != null) {
                throw new IllegalStateException("该设备已被其他用户邀请");
            }
        }

        // 5. 创建邀请记录
        InviteRecord inviteRecord = new InviteRecord();
        inviteRecord.setInviterOpenid(inviter.getOpenid());
        inviteRecord.setInviteeOpenid(userOpenid);
        inviteRecord.setInviteeDeviceId(deviceId);
        inviteRecord.setInviteCode(inviteCode);
        inviteRecord.setInviteePaid(0);
        inviteRecord.setRewardIssued(0);
        inviteRecord.setCreatedAt(LocalDateTime.now());
        inviteRecord.setUpdatedAt(LocalDateTime.now());
        inviteRecordMapper.insert(inviteRecord);

        // 6. 更新被邀请人的invited_by字段
        User invitee = userMapper.selectByOpenid(userOpenid);
        if (invitee != null) {
            invitee.setInvitedBy(inviteCode);
            userMapper.updateById(invitee);
        }

        log.info("邀请关系绑定成功: inviterOpenid={}, inviteeOpenid={}, inviteCode={}", 
                inviter.getOpenid(), userOpenid, inviteCode);
    }

    @Override
    public InviteStatsResponse getInviteStats(String userOpenid) {
        // 1. 获取用户信息
        User user = userMapper.selectByOpenid(userOpenid);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        // 2. 确保用户有邀请码
        String inviteCode = user.getInviteCode();
        if (inviteCode == null || inviteCode.isEmpty()) {
            inviteCode = generateInviteCode(userOpenid);
        }

        // 3. 统计邀请人数
        int invitedCount = inviteRecordMapper.countByInviterOpenid(userOpenid);

        // 4. 统计已获得奖励天数（每个已付费的被邀请人获得7天）
        int rewardIssuedCount = inviteRecordMapper.countRewardIssuedByInviterOpenid(userOpenid);
        int rewardDays = rewardIssuedCount * REWARD_DAYS_PER_INVITE;

        // 5. 生成邀请链接
        String inviteLink = inviteBaseUrl + "?code=" + inviteCode;

        return InviteStatsResponse.builder()
                .inviteCode(inviteCode)
                .inviteLink(inviteLink)
                .invitedCount(invitedCount)
                .rewardDays(rewardDays)
                .build();
    }

    @Override
    @Transactional
    public String generateInviteCode(String userOpenid) {
        User user = userMapper.selectByOpenid(userOpenid);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        // 如果已有邀请码，直接返回
        if (user.getInviteCode() != null && !user.getInviteCode().isEmpty()) {
            return user.getInviteCode();
        }

        // 生成唯一邀请码
        String inviteCode;
        int maxAttempts = 10;
        int attempts = 0;
        do {
            inviteCode = generateRandomCode();
            attempts++;
            // 检查邀请码是否已存在
            User existingUser = userMapper.selectByInviteCode(inviteCode);
            if (existingUser == null) {
                break;
            }
            if (attempts >= maxAttempts) {
                throw new RuntimeException("生成邀请码失败，请稍后重试");
            }
        } while (true);

        // 更新用户邀请码
        user.setInviteCode(inviteCode);
        userMapper.updateById(user);

        log.info("生成邀请码成功: userOpenid={}, inviteCode={}", userOpenid, inviteCode);
        return inviteCode;
    }

    /**
     * 生成随机邀请码
     */
    private String generateRandomCode() {
        StringBuilder sb = new StringBuilder(INVITE_CODE_LENGTH);
        for (int i = 0; i < INVITE_CODE_LENGTH; i++) {
            int index = random.nextInt(INVITE_CODE_CHARS.length());
            sb.append(INVITE_CODE_CHARS.charAt(index));
        }
        return sb.toString();
    }
}
