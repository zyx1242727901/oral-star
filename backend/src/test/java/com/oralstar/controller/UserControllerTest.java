package com.oralstar.controller;

import com.oralstar.dto.LoginResponse;
import com.oralstar.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户控制器单元测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void login_Success() throws Exception {
        // 准备测试数据
        LoginResponse response = LoginResponse.builder()
                .isNewUser(true)
                .token("test_token")
                .hasChild(false)
                .userInfo(LoginResponse.UserInfo.builder()
                        .openid("test_openid")
                        .isVip(false)
                        .trialStarted(false)
                        .trialExpired(false)
                        .inviteCode("ABC123")
                        .build())
                .build();

        when(userService.login(any())).thenReturn(response);

        // 执行测试
        mockMvc.perform(post("/v1/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"test_code\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.isNewUser").value(true))
                .andExpect(jsonPath("$.data.token").value("test_token"))
                .andExpect(jsonPath("$.data.hasChild").value(false));
    }

    @Test
    void login_CodeEmpty_ShouldReturnBadRequest() throws Exception {
        // 执行测试 - code为空
        mockMvc.perform(post("/v1/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_CodeNull_ShouldReturnBadRequest() throws Exception {
        // 执行测试 - code为null
        mockMvc.perform(post("/v1/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
