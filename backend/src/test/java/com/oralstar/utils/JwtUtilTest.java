package com.oralstar.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JWT工具类单元测试
 */
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // 设置测试用的secret和expiration
        ReflectionTestUtils.setField(jwtUtil, "secret", "test-jwt-secret-key-for-unit-testing-only-32chars");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 604800000L); // 7天
    }

    @Test
    void generateToken_ShouldReturnValidToken() {
        String openid = "test_openid_123";
        
        String token = jwtUtil.generateToken(openid);
        
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void getOpenidFromToken_ShouldReturnCorrectOpenid() {
        String openid = "test_openid_123";
        String token = jwtUtil.generateToken(openid);
        
        String extractedOpenid = jwtUtil.getOpenidFromToken(token);
        
        assertEquals(openid, extractedOpenid);
    }

    @Test
    void validateToken_ValidToken_ShouldReturnTrue() {
        String openid = "test_openid_123";
        String token = jwtUtil.generateToken(openid);
        
        boolean isValid = jwtUtil.validateToken(token);
        
        assertTrue(isValid);
    }

    @Test
    void validateToken_InvalidToken_ShouldReturnFalse() {
        String invalidToken = "invalid.token.here";
        
        boolean isValid = jwtUtil.validateToken(invalidToken);
        
        assertFalse(isValid);
    }

    @Test
    void validateToken_EmptyToken_ShouldReturnFalse() {
        boolean isValid = jwtUtil.validateToken("");
        
        assertFalse(isValid);
    }

    @Test
    void isTokenExpired_ValidToken_ShouldReturnFalse() {
        String openid = "test_openid_123";
        String token = jwtUtil.generateToken(openid);
        
        boolean isExpired = jwtUtil.isTokenExpired(token);
        
        assertFalse(isExpired);
    }

    @Test
    void isTokenExpired_InvalidToken_ShouldReturnTrue() {
        boolean isExpired = jwtUtil.isTokenExpired("invalid.token");
        
        assertTrue(isExpired);
    }
}
