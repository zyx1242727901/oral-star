package com.oralstar.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.oralstar.dto.LoginRequest;
import com.oralstar.dto.LoginResponse;
import com.oralstar.entity.User;
import com.oralstar.exception.BusinessException;
import com.oralstar.mapper.ChildMapper;
import com.oralstar.mapper.UserMapper;
import com.oralstar.service.TrialService;
import com.oralstar.service.UserService;
import com.oralstar.utils.InviteCodeGenerator;
import com.oralstar.utils.JwtUtil;
import com.oralstar.utils.WxApiUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final ChildMapper childMapper;
    private final WxApiUtil wxApiUtil;
    private final JwtUtil jwtUtil;
    private final InviteCodeGenerator inviteCodeGenerator;
    private final TrialService trialService;

    /**
     * 试用期天数
     */
    private static final int TRIAL_DAYS = 7;

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        // 1. 调用微信接口换取openid
        WxApiUtil.WxLoginResult wxResult = wxApiUtil.code2Session(request.getCode());

        if (!wxResult.isSuccess()) {
            // 根据错误码返回不同的错误信息
            if (wxResult.getErrcode() != null && wxResult.getErrcode() == -1) {
                throw new BusinessException(500, "服务暂时不可用，请重试");
            }
            throw new BusinessException(400, "微信登录失败");
        }

        String openid = wxResult.getOpenid();
        String unionid = wxResult.getUnionid();

        // 2. 查询用户是否存在
        User user = userMapper.selectByOpenid(openid);
        boolean isNewUser = (user == null);

        if (isNewUser) {
            // 3. 新用户：创建用户记录
            user = createNewUser(openid, unionid, request.getInviteCode());
        } else {
            // 4. 老用户：更新最后登录时间
            user.setLastLoginAt(LocalDateTime.now());
            userMapper.updateById(user);
        }

        // 5. 检查并处理试用期状态（老用户）
        if (!isNewUser) {
            user = checkAndUpdateTrialStatus(user);
        }

        // 6. 生成JWT token
        String token = jwtUtil.generateToken(openid);

        // 7. 查询是否已创建孩子档案
        boolean hasChild = childMapper.existsByUserOpenid(openid);

        // 8. 获取冻结的孩子数量
        int frozenChildrenCount = trialService.getFrozenChildrenCount(openid);

        // 9. 构建响应
        return LoginResponse.builder()
                .isNewUser(isNewUser)
                .token(token)
                .userInfo(buildUserInfo(user))
                .hasChild(hasChild)
                .frozenChildrenCount(frozenChildrenCount)
                .build();
    }

    /**
     * 检查并更新用户的试用期状态
     * 在登录时实时检查，作为定时任务的补充
     */
    private User checkAndUpdateTrialStatus(User user) {
        String openid = user.getOpenid();
        
        // 如果是VIP用户，跳过试用期检查
        if (Boolean.TRUE.equals(user.getIsVip())) {
            // 检查VIP是否过期
            if (user.getVipExpireTime() != null && LocalDateTime.now().isAfter(user.getVipExpireTime())) {
                // VIP已过期，降级为普通用户
                log.info("用户VIP已过期，降级为普通用户: openid={}", openid);
                LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(User::getOpenid, openid)
                            .set(User::getIsVip, false);
                userMapper.update(null, updateWrapper);
                
                user.setIsVip(false);
                
                // 冻结超过限制的孩子档案
                trialService.freezeExcessChildren(openid);
            }
            return user;
        }
        
        // 检查试用期是否已过期
        if (trialService.checkTrialExpired(openid)) {
            // 试用期已过期，更新状态
            if (!Boolean.TRUE.equals(user.getTrialExpired())) {
                log.info("用户试用期已过期，更新状态: openid={}", openid);
                LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(User::getOpenid, openid)
                            .set(User::getTrialExpired, true)
                            .set(User::getIsVip, false);
                userMapper.update(null, updateWrapper);
                
                user.setTrialExpired(true);
                user.setIsVip(false);
                
                // 冻结超过限制的孩子档案
                trialService.freezeExcessChildren(openid);
            }
        }
        
        return user;
    }

    /**
     * 创建新用户
     */
    private User createNewUser(String openid, String unionid, String invitedByCode) {
        User user = new User();
        user.setOpenid(openid);
        user.setUnionid(unionid);
        user.setIsVip(false);
        user.setTrialStarted(false);
        user.setTrialExpired(false);
        user.setInviteCode(generateUniqueInviteCode());
        user.setCreatedAt(LocalDateTime.now());
        user.setLastLoginAt(LocalDateTime.now());

        // 处理邀请关系
        if (invitedByCode != null && !invitedByCode.isEmpty()) {
            // 验证邀请码是否有效
            User inviter = userMapper.selectByInviteCode(invitedByCode);
            if (inviter != null) {
                user.setInvitedBy(invitedByCode);
                log.info("用户 {} 通过邀请码 {} 注册", openid, invitedByCode);
            }
        }

        userMapper.insert(user);
        log.info("创建新用户: openid={}, inviteCode={}", openid, user.getInviteCode());

        return user;
    }

    /**
     * 生成唯一的邀请码
     */
    private String generateUniqueInviteCode() {
        String code;
        int maxAttempts = 10;
        int attempts = 0;

        do {
            code = inviteCodeGenerator.generate();
            attempts++;
            if (attempts >= maxAttempts) {
                throw new BusinessException(500, "生成邀请码失败，请重试");
            }
        } while (userMapper.countByInviteCode(code) > 0);

        return code;
    }

    /**
     * 构建用户信息响应
     */
    private LoginResponse.UserInfo buildUserInfo(User user) {
        return LoginResponse.UserInfo.builder()
                .openid(user.getOpenid())
                .isVip(user.getIsVip())
                .trialStarted(user.getTrialStarted())
                .trialExpired(user.getTrialExpired())
                .inviteCode(user.getInviteCode())
                .build();
    }

    @Override
    public User getUserByOpenid(String openid) {
        return userMapper.selectByOpenid(openid);
    }

    @Override
    public boolean existsByOpenid(String openid) {
        return userMapper.selectByOpenid(openid) != null;
    }
}
