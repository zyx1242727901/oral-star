package com.oralstar.service.impl;

import com.oralstar.dto.MakeupCheckinRequest;
import com.oralstar.dto.MakeupCheckinResponse;
import com.oralstar.entity.CheckinRecord;
import com.oralstar.entity.Child;
import com.oralstar.entity.MakeupCard;
import com.oralstar.entity.User;
import com.oralstar.mapper.CheckinRecordMapper;
import com.oralstar.mapper.ChildMapper;
import com.oralstar.mapper.MakeupCardMapper;
import com.oralstar.mapper.UserMapper;
import com.oralstar.service.CheckinService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 打卡服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CheckinServiceImpl implements CheckinService {

    private final UserMapper userMapper;
    private final ChildMapper childMapper;
    private final MakeupCardMapper makeupCardMapper;
    private final CheckinRecordMapper checkinRecordMapper;

    @Override
    @Transactional
    public MakeupCheckinResponse makeupCheckin(String userOpenid, MakeupCheckinRequest request) {
        Long childId = request.getChildId();
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        // 1. 检查用户是否为VIP
        User user = userMapper.selectByOpenid(userOpenid);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (!Boolean.TRUE.equals(user.getIsVip()) || 
            (user.getVipExpireTime() != null && user.getVipExpireTime().isBefore(now))) {
            throw new IllegalStateException("补签卡仅限会员使用");
        }

        // 2. 检查孩子是否属于该用户
        Child child = childMapper.selectById(childId);
        if (child == null || !child.getUserOpenid().equals(userOpenid)) {
            throw new IllegalArgumentException("孩子不存在或不属于当前用户");
        }

        // 3. 检查昨天是否已打卡
        CheckinRecord yesterdayRecord = checkinRecordMapper.selectByChildIdAndDate(childId, yesterday);
        if (yesterdayRecord != null) {
            throw new IllegalStateException("昨天已完成打卡，无需补签");
        }

        // 4. 检查是否有可用的补签卡
        MakeupCard validCard = makeupCardMapper.selectValidCard(userOpenid, now);
        if (validCard == null) {
            throw new IllegalStateException("您没有可用的补签卡");
        }

        // 5. 使用补签卡
        validCard.setStatus(MakeupCard.STATUS_USED);
        validCard.setUsedAt(now);
        validCard.setUsedForChildId(childId);
        makeupCardMapper.updateById(validCard);

        // 6. 创建昨天的打卡记录（补签）
        CheckinRecord makeupRecord = new CheckinRecord();
        makeupRecord.setChildId(childId);
        makeupRecord.setCheckinDate(yesterday);
        makeupRecord.setQuestionsCompleted(0); // 补签不计入题数
        makeupRecord.setIsTargetReached(true); // 补签视为达成目标
        makeupRecord.setIsMakeup(true); // 标记为补签
        makeupRecord.setCreatedAt(now);
        checkinRecordMapper.insert(makeupRecord);

        // 7. 计算新的连续打卡天数
        Integer newStreakDays = checkinRecordMapper.calculateStreakDays(childId, today);
        if (newStreakDays == null) {
            newStreakDays = 0;
        }

        log.info("补签成功: userOpenid={}, childId={}, yesterday={}, newStreakDays={}", 
                userOpenid, childId, yesterday, newStreakDays);

        return MakeupCheckinResponse.builder()
                .success(true)
                .newStreakDays(newStreakDays)
                .build();
    }

    @Override
    public boolean hasValidMakeupCard(String userOpenid) {
        return getValidMakeupCardCount(userOpenid) > 0;
    }

    @Override
    public int getValidMakeupCardCount(String userOpenid) {
        LocalDateTime now = LocalDateTime.now();
        return makeupCardMapper.countValidCards(userOpenid, now);
    }
}
