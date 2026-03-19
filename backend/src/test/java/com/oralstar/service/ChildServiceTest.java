package com.oralstar.service;

import com.oralstar.dto.CreateChildRequest;
import com.oralstar.dto.ChildResponse;
import com.oralstar.entity.Child;
import com.oralstar.exception.BusinessException;
import com.oralstar.mapper.ChildMapper;
import com.oralstar.service.impl.ChildServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 孩子档案服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class ChildServiceTest {

    @Mock
    private ChildMapper childMapper;

    @InjectMocks
    private ChildServiceImpl childService;

    private CreateChildRequest validRequest;
    private String testOpenid;

    @BeforeEach
    void setUp() {
        testOpenid = "test_openid";
        
        validRequest = new CreateChildRequest();
        validRequest.setName("小明");
        validRequest.setGrade(1);
        validRequest.setQuizResults(Arrays.asList(true, true, false));
    }

    @Test
    void createChild_Success_FirstChild() {
        // 准备数据
        when(childMapper.countByUserOpenid(testOpenid)).thenReturn(0);
        when(childMapper.insert(any(Child.class))).thenAnswer(invocation -> {
            Child child = invocation.getArgument(0);
            child.setId(1L);
            return 1;
        });

        // 执行测试
        ChildResponse response = childService.createChild(testOpenid, validRequest);

        // 验证结果
        assertNotNull(response);
        assertEquals("小明", response.getName());
        assertEquals(1, response.getGrade());
        assertTrue(response.getIsActive()); // 第一个孩子自动激活
        assertFalse(response.getIsFrozen());
        assertEquals(20, response.getDailyTarget());
        assertEquals(1, response.getLevel());
        assertEquals(0, response.getExp());
        
        // 验证难度计算：2对 → normal
        assertEquals("grade1_normal", response.getDifficulty());

        verify(childMapper, times(1)).insert(any(Child.class));
    }

    @Test
    void createChild_Success_SecondChild() {
        // 准备数据 - 已有1个孩子
        when(childMapper.countByUserOpenid(testOpenid)).thenReturn(1);
        when(childMapper.insert(any(Child.class))).thenAnswer(invocation -> {
            Child child = invocation.getArgument(0);
            child.setId(2L);
            return 1;
        });

        // 执行测试
        ChildResponse response = childService.createChild(testOpenid, validRequest);

        // 验证结果
        assertNotNull(response);
        assertFalse(response.getIsActive()); // 第二个孩子不自动激活
    }

    @Test
    void createChild_ExceedMaxChildren_ShouldThrowException() {
        // 准备数据 - 已有3个孩子
        when(childMapper.countByUserOpenid(testOpenid)).thenReturn(3);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            childService.createChild(testOpenid, validRequest);
        });

        assertEquals(400, exception.getCode());
        assertEquals("最多只能创建3个孩子档案", exception.getMessage());
        verify(childMapper, never()).insert(any(Child.class));
    }

    @Test
    void createChild_AllCorrect_ShouldReturnHardDifficulty() {
        // 准备数据 - 全对
        validRequest.setQuizResults(Arrays.asList(true, true, true));
        when(childMapper.countByUserOpenid(testOpenid)).thenReturn(0);
        when(childMapper.insert(any(Child.class))).thenAnswer(invocation -> {
            Child child = invocation.getArgument(0);
            child.setId(1L);
            return 1;
        });

        // 执行测试
        ChildResponse response = childService.createChild(testOpenid, validRequest);

        // 验证难度：全对 → hard
        assertEquals("grade1_hard", response.getDifficulty());
    }

    @Test
    void createChild_OneCorrect_ShouldReturnEasyDifficulty() {
        // 准备数据 - 1对
        validRequest.setQuizResults(Arrays.asList(true, false, false));
        when(childMapper.countByUserOpenid(testOpenid)).thenReturn(0);
        when(childMapper.insert(any(Child.class))).thenAnswer(invocation -> {
            Child child = invocation.getArgument(0);
            child.setId(1L);
            return 1;
        });

        // 执行测试
        ChildResponse response = childService.createChild(testOpenid, validRequest);

        // 验证难度：1对 → easy
        assertEquals("grade1_easy", response.getDifficulty());
    }

    @Test
    void createChild_AllWrong_ShouldReturnEasyDifficulty() {
        // 准备数据 - 全错
        validRequest.setQuizResults(Arrays.asList(false, false, false));
        when(childMapper.countByUserOpenid(testOpenid)).thenReturn(0);
        when(childMapper.insert(any(Child.class))).thenAnswer(invocation -> {
            Child child = invocation.getArgument(0);
            child.setId(1L);
            return 1;
        });

        // 执行测试
        ChildResponse response = childService.createChild(testOpenid, validRequest);

        // 验证难度：全错 → easy
        assertEquals("grade1_easy", response.getDifficulty());
    }

    @Test
    void createChild_Grade3_ShouldReturnGrade3Difficulty() {
        // 准备数据 - 3年级
        validRequest.setGrade(3);
        validRequest.setQuizResults(Arrays.asList(true, true, false));
        when(childMapper.countByUserOpenid(testOpenid)).thenReturn(0);
        when(childMapper.insert(any(Child.class))).thenAnswer(invocation -> {
            Child child = invocation.getArgument(0);
            child.setId(1L);
            return 1;
        });

        // 执行测试
        ChildResponse response = childService.createChild(testOpenid, validRequest);

        // 验证难度包含正确的年级
        assertEquals("grade3_normal", response.getDifficulty());
    }

    @Test
    void createChild_WithAvatarId_ShouldUseProvidedAvatar() {
        // 准备数据 - 指定头像
        validRequest.setAvatarId(5);
        when(childMapper.countByUserOpenid(testOpenid)).thenReturn(0);
        when(childMapper.insert(any(Child.class))).thenAnswer(invocation -> {
            Child child = invocation.getArgument(0);
            child.setId(1L);
            return 1;
        });

        // 执行测试
        ChildResponse response = childService.createChild(testOpenid, validRequest);

        // 验证使用了指定的头像
        assertEquals(5, response.getAvatarId());
    }

    @Test
    void countChildren_ShouldReturnCorrectCount() {
        when(childMapper.countByUserOpenid(testOpenid)).thenReturn(2);

        int count = childService.countChildren(testOpenid);

        assertEquals(2, count);
    }

    @Test
    void hasChildren_WithChildren_ShouldReturnTrue() {
        when(childMapper.existsByUserOpenid(testOpenid)).thenReturn(true);

        boolean result = childService.hasChildren(testOpenid);

        assertTrue(result);
    }

    @Test
    void hasChildren_WithoutChildren_ShouldReturnFalse() {
        when(childMapper.existsByUserOpenid(testOpenid)).thenReturn(false);

        boolean result = childService.hasChildren(testOpenid);

        assertFalse(result);
    }
}
