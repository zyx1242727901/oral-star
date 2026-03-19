package com.oralstar.utils;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 邀请码生成器单元测试
 */
class InviteCodeGeneratorTest {

    private final InviteCodeGenerator generator = new InviteCodeGenerator();

    @Test
    void generate_ShouldReturn6CharacterCode() {
        String code = generator.generate();
        
        assertNotNull(code);
        assertEquals(6, code.length());
    }

    @Test
    void generate_ShouldOnlyContainValidCharacters() {
        String validChars = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";
        
        for (int i = 0; i < 100; i++) {
            String code = generator.generate();
            for (char c : code.toCharArray()) {
                assertTrue(validChars.indexOf(c) >= 0, 
                    "Invalid character found: " + c);
            }
        }
    }

    @Test
    void generate_ShouldNotContainConfusingCharacters() {
        String confusingChars = "01OIL";
        
        for (int i = 0; i < 100; i++) {
            String code = generator.generate();
            for (char c : confusingChars.toCharArray()) {
                assertFalse(code.contains(String.valueOf(c)), 
                    "Confusing character found: " + c);
            }
        }
    }

    @Test
    void generate_ShouldGenerateUniqueCodesWithHighProbability() {
        Set<String> codes = new HashSet<>();
        int totalCodes = 1000;
        
        for (int i = 0; i < totalCodes; i++) {
            codes.add(generator.generate());
        }
        
        // 允许极少量的重复（概率非常低）
        assertTrue(codes.size() > totalCodes * 0.99, 
            "Too many duplicate codes generated");
    }
}
