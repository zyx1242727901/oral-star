package com.oralstar.service.impl;

import com.oralstar.dto.PasswordVerifyResponse;
import com.oralstar.entity.User;
import com.oralstar.exception.BusinessException;
import com.oralstar.mapper.UserMapper;
import com.oralstar.service.PasswordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 密码服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordServiceImpl implements PasswordService {

    private final UserMapper userMapper;

    /**
     * 最大失败次数
     */
    private static final int MAX_FAIL_COUNT = 5;

    /**
     * 锁定时间（分钟）
     */
    private static final int LOCK_MINUTES = 10;

    @Override
    @Transactional
    public boolean setPassword(String userOpenid, String password) {
        // 1. 获取用户
        User user = userMapper.selectById(userOpenid);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        // 2. 验证密码格式
        if (!isValidPassword(password)) {
            throw new BusinessException(400, "密码必须为4-6位数字");
        }

        // 3. 计算密码哈希
        String passwordHash = hashPassword(password);

        // 4. 更新用户密码
        user.setPasswordHash(passwordHash);
        user.setPasswordFailCount(0);
        user.setPasswordLockedUntil(null);
        userMapper.updateById(user);

        log.info("用户设置密码成功: userOpenid={}", userOpenid);
        return true;
    }

    @Override
    @Transactional
    public PasswordVerifyResponse verifyPassword(String userOpenid, String password) {
        // 1. 获取用户
        User user = userMapper.selectById(userOpenid);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        // 2. 检查是否已设置密码
        if (user.getPasswordHash() == null || user.getPasswordHash().isEmpty()) {
            // 未设置密码，允许直接进入
            log.info("用户未设置密码，允许直接进入: userOpenid={}", userOpenid);
            return PasswordVerifyResponse.noPassword();
        }

        // 3. 检查是否被锁定
        if (isLocked(user)) {
            long remainingSeconds = ChronoUnit.SECONDS.between(
                    LocalDateTime.now(), user.getPasswordLockedUntil());
            log.warn("用户密码已锁定: userOpenid={}, remainingSeconds={}", userOpenid, remainingSeconds);
            return PasswordVerifyResponse.locked(remainingSeconds);
        }

        // 4. 验证密码
        String inputHash = hashPassword(password);
        if (inputHash.equals(user.getPasswordHash())) {
            // 验证成功，重置失败次数
            user.setPasswordFailCount(0);
            user.setPasswordLockedUntil(null);
            userMapper.updateById(user);
            log.info("用户密码验证成功: userOpenid={}", userOpenid);
            return PasswordVerifyResponse.success();
        }

        // 5. 验证失败，增加失败次数
        int failCount = (user.getPasswordFailCount() == null ? 0 : user.getPasswordFailCount()) + 1;
        user.setPasswordFailCount(failCount);

        if (failCount >= MAX_FAIL_COUNT) {
            // 达到最大失败次数，锁定账户
            user.setPasswordLockedUntil(LocalDateTime.now().plusMinutes(LOCK_MINUTES));
            userMapper.updateById(user);
            log.warn("用户密码验证失败次数过多，已锁定: userOpenid={}", userOpenid);
            return PasswordVerifyResponse.locked(LOCK_MINUTES * 60L);
        }

        userMapper.updateById(user);
        int remainingAttempts = MAX_FAIL_COUNT - failCount;
        log.warn("用户密码验证失败: userOpenid={}, failCount={}, remainingAttempts={}", 
                userOpenid, failCount, remainingAttempts);
        return PasswordVerifyResponse.failed(remainingAttempts);
    }

    @Override
    @Transactional
    public boolean resetPassword(String userOpenid, String newPassword) {
        // 1. 获取用户
        User user = userMapper.selectById(userOpenid);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        // 2. 验证密码格式
        if (!isValidPassword(newPassword)) {
            throw new BusinessException(400, "密码必须为4-6位数字");
        }

        // 3. 计算密码哈希
        String passwordHash = hashPassword(newPassword);

        // 4. 更新用户密码，同时解除锁定
        user.setPasswordHash(passwordHash);
        user.setPasswordFailCount(0);
        user.setPasswordLockedUntil(null);
        userMapper.updateById(user);

        log.info("用户重置密码成功: userOpenid={}", userOpenid);
        return true;
    }

    @Override
    public boolean hasPassword(String userOpenid) {
        User user = userMapper.selectById(userOpenid);
        if (user == null) {
            return false;
        }
        return user.getPasswordHash() != null && !user.getPasswordHash().isEmpty();
    }

    /**
     * 检查用户是否被锁定
     */
    private boolean isLocked(User user) {
        if (user.getPasswordLockedUntil() == null) {
            return false;
        }
        return LocalDateTime.now().isBefore(user.getPasswordLockedUntil());
    }

    /**
     * 验证密码格式（4-6位数字）
     */
    private boolean isValidPassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        return password.matches("^\\d{4,6}$");
    }

    /**
     * 计算密码的SHA-256哈希值
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }
}
