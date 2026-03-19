package com.oralstar.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.oralstar.entity.Child;
import com.oralstar.entity.User;
import com.oralstar.mapper.ChildMapper;
import com.oralstar.mapper.UserMapper;
import com.oralstar.service.TrialService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 试用期服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TrialServiceImpl implements TrialService {

    private final UserMapper userMapper;
    private final ChildMapper childMapper;

    /**
     * 试用期天数
     */
    private static final int TRIAL_DAYS = 7;

    /**
     * 免费用户最大孩子数量
     */
    private static final int FREE_USER_MAX_CHILDREN = 3;

    @Override
    @Transactional
    public int processExpiredTrialUsers() {
        log.info("开始处理试用期到期用户...");
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime trialExpireThreshold = now.minusDays(TRIAL_DAYS);
        
        // 查询所有试用期已开始、未过期、非VIP的用户
        // 条件：trial_started=true AND trial_expired=false AND is_vip=false AND trial_start_time < (now - 7天)
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getTrialStarted, true)
                   .eq(User::getTrialExpired, false)
                   .eq(User::getIsVip, false)
                   .lt(User::getTrialStartTime, trialExpireThreshold);
        
        List<User> expiredUsers = userMapper.selectList(queryWrapper);
        
        if (expiredUsers.isEmpty()) {
            log.info("没有需要处理的试用期到期用户");
            return 0;
        }
        
        int processedCount = 0;
        int errorCount = 0;
        
        for (User user : expiredUsers) {
            try {
                processExpiredUser(user);
                processedCount++;
            } catch (Exception e) {
                errorCount++;
                log.error("处理用户试用期到期失败: openid={}, error={}", user.getOpenid(), e.getMessage(), e);
                // 单个用户处理失败不影响其他用户
            }
        }
        
        log.info("试用期到期处理完成: 总数={}, 成功={}, 失败={}", expiredUsers.size(), processedCount, errorCount);
        return processedCount;
    }

    /**
     * 处理单个试用期到期用户
     */
    private void processExpiredUser(User user) {
        log.info("处理试用期到期用户: openid={}", user.getOpenid());
        
        // 1. 更新用户状态：标记试用期已过期
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getOpenid, user.getOpenid())
                    .set(User::getTrialExpired, true)
                    .set(User::getIsVip, false)
                    .set(User::getVipExpireTime, null);
        
        userMapper.update(null, updateWrapper);
        
        // 2. 冻结超过限制的孩子档案
        int frozenCount = freezeExcessChildren(user.getOpenid());
        
        log.info("用户试用期到期处理完成: openid={}, 冻结孩子数={}", user.getOpenid(), frozenCount);
    }

    @Override
    @Transactional
    public int freezeExcessChildren(String userOpenid) {
        // 查询用户的所有孩子，按创建时间排序
        List<Child> children = childMapper.selectByUserOpenid(userOpenid);
        
        if (children.size() <= FREE_USER_MAX_CHILDREN) {
            // 孩子数量未超过限制，无需冻结
            return 0;
        }
        
        int frozenCount = 0;
        
        // 保留前3个（按创建时间），冻结其余的
        for (int i = FREE_USER_MAX_CHILDREN; i < children.size(); i++) {
            Child child = children.get(i);
            
            // 如果已经冻结，跳过
            if (Boolean.TRUE.equals(child.getIsFrozen())) {
                continue;
            }
            
            // 冻结孩子档案
            LambdaUpdateWrapper<Child> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Child::getId, child.getId())
                        .set(Child::getIsFrozen, true)
                        .set(Child::getIsActive, false); // 冻结的孩子不能是激活状态
            
            childMapper.update(null, updateWrapper);
            frozenCount++;
            
            log.info("冻结孩子档案: childId={}, name={}", child.getId(), child.getName());
        }
        
        // 如果当前激活的孩子被冻结了，需要切换到第一个未冻结的孩子
        ensureActiveChild(userOpenid);
        
        return frozenCount;
    }

    /**
     * 确保用户有一个激活的孩子
     */
    private void ensureActiveChild(String userOpenid) {
        // 检查是否有激活的孩子
        LambdaQueryWrapper<Child> activeQuery = new LambdaQueryWrapper<>();
        activeQuery.eq(Child::getUserOpenid, userOpenid)
                  .eq(Child::getIsActive, true)
                  .eq(Child::getIsFrozen, false);
        
        Long activeCount = childMapper.selectCount(activeQuery);
        
        if (activeCount > 0) {
            // 已有激活的孩子，无需处理
            return;
        }
        
        // 查找第一个未冻结的孩子并激活
        LambdaQueryWrapper<Child> unfrozenQuery = new LambdaQueryWrapper<>();
        unfrozenQuery.eq(Child::getUserOpenid, userOpenid)
                    .eq(Child::getIsFrozen, false)
                    .orderByAsc(Child::getCreatedAt)
                    .last("LIMIT 1");
        
        Child firstUnfrozen = childMapper.selectOne(unfrozenQuery);
        
        if (firstUnfrozen != null) {
            LambdaUpdateWrapper<Child> activateWrapper = new LambdaUpdateWrapper<>();
            activateWrapper.eq(Child::getId, firstUnfrozen.getId())
                          .set(Child::getIsActive, true);
            
            childMapper.update(null, activateWrapper);
            log.info("自动激活孩子: childId={}, name={}", firstUnfrozen.getId(), firstUnfrozen.getName());
        }
    }

    @Override
    @Transactional
    public int unfreezeAllChildren(String userOpenid) {
        // 解冻用户的所有孩子档案
        LambdaUpdateWrapper<Child> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Child::getUserOpenid, userOpenid)
                    .eq(Child::getIsFrozen, true)
                    .set(Child::getIsFrozen, false);
        
        int unfrozenCount = childMapper.update(null, updateWrapper);
        
        if (unfrozenCount > 0) {
            log.info("解冻孩子档案: userOpenid={}, 解冻数量={}", userOpenid, unfrozenCount);
        }
        
        return unfrozenCount;
    }

    @Override
    public boolean checkTrialExpired(String userOpenid) {
        User user = userMapper.selectByOpenid(userOpenid);
        
        if (user == null) {
            return false;
        }
        
        // 如果是VIP用户，不检查试用期
        if (Boolean.TRUE.equals(user.getIsVip())) {
            return false;
        }
        
        // 如果已标记为试用期过期
        if (Boolean.TRUE.equals(user.getTrialExpired())) {
            return true;
        }
        
        // 如果试用期未开始，不算过期
        if (!Boolean.TRUE.equals(user.getTrialStarted()) || user.getTrialStartTime() == null) {
            return false;
        }
        
        // 检查试用期是否已过期
        LocalDateTime trialExpireTime = user.getTrialStartTime().plusDays(TRIAL_DAYS);
        return LocalDateTime.now().isAfter(trialExpireTime);
    }

    @Override
    public int getFrozenChildrenCount(String userOpenid) {
        LambdaQueryWrapper<Child> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Child::getUserOpenid, userOpenid)
                   .eq(Child::getIsFrozen, true);
        
        return Math.toIntExact(childMapper.selectCount(queryWrapper));
    }
}
