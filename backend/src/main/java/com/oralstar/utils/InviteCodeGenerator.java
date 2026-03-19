package com.oralstar.utils;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * 邀请码生成器
 * 生成6位字母数字组合的唯一邀请码
 */
@Component
public class InviteCodeGenerator {

    /**
     * 邀请码字符集（排除容易混淆的字符：0, O, 1, I, L）
     */
    private static final String CHARACTERS = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";

    /**
     * 邀请码长度
     */
    private static final int CODE_LENGTH = 6;

    private final SecureRandom random = new SecureRandom();

    /**
     * 生成6位邀请码
     *
     * @return 邀请码
     */
    public String generate() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            code.append(CHARACTERS.charAt(index));
        }
        return code.toString();
    }
}
