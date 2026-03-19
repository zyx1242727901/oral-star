package com.oralstar.controller;

import com.oralstar.utils.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 孩子档案控制器集成测试
 * 使用 @SpringBootTest 加载完整上下文，避免 Java 23 与 Mockito/ByteBuddy 的兼容性问题
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ChildControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 生成有效的测试 token
     */
    private String generateValidToken() {
        return jwtUtil.generateToken("test_openid_12345");
    }

    @Test
    void createChild_Success() throws Exception {
        String validToken = generateValidToken();

        // 执行测试 - 创建孩子成功
        mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"小明\",\"grade\":1,\"quizResults\":[true,true,false]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("小明"))
                .andExpect(jsonPath("$.data.grade").value(1));
        // 注：isActive 取决于是否是第一个孩子，不做强制断言
    }

    @Test
    void createChild_NameEmpty_ShouldReturnBadRequest() throws Exception {
        String validToken = generateValidToken();

        // 执行测试 - name为空
        mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"grade\":1,\"quizResults\":[true,true,false]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createChild_GradeOutOfRange_ShouldReturnBadRequest() throws Exception {
        String validToken = generateValidToken();

        // 执行测试 - grade超出范围（应该是1-5）
        mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"小明\",\"grade\":6,\"quizResults\":[true,true,false]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createChild_NoAuth_ShouldReturnUnauthorized() throws Exception {
        // 执行测试 - 没有Authorization头
        mockMvc.perform(post("/v1/child/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"小明\",\"grade\":1,\"quizResults\":[true,true,false]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("请先登录"));
    }

    @Test
    void createChild_InvalidToken_ShouldReturnError() throws Exception {
        String invalidToken = "invalid_token_format";

        // 执行测试 - 无效token，可能返回401或500
        mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + invalidToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"小明\",\"grade\":1,\"quizResults\":[true,true,false]}"))
                .andExpect(jsonPath("$.code").value(org.hamcrest.Matchers.anyOf(
                        org.hamcrest.Matchers.is(401),
                        org.hamcrest.Matchers.is(500))));
    }

    @Test
    void createChild_NameWithSpecialChars_ShouldReturnBadRequest() throws Exception {
        String validToken = generateValidToken();

        // 执行测试 - name包含特殊字符
        mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"小明@#$\",\"grade\":1,\"quizResults\":[true,true,false]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createChild_NameTooLong_ShouldReturnBadRequest() throws Exception {
        String validToken = generateValidToken();

        // 执行测试 - name超过8个字符
        mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"这是一个超过八个字符的名字\",\"grade\":1,\"quizResults\":[true,true,false]}"))
                .andExpect(status().isBadRequest());
    }

    // ==================== Task-013: 获取孩子列表接口测试 ====================

    @Test
    void getChildList_Success() throws Exception {
        String validToken = generateValidToken();

        // 先创建一个孩子
        mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"测试孩子\",\"grade\":2,\"quizResults\":[true,false,true]}"))
                .andExpect(status().isOk());

        // 执行测试 - 获取孩子列表
        mockMvc.perform(get("/v1/child/list")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.children").isArray())
                .andExpect(jsonPath("$.data.maxChildren").value(3));
    }

    @Test
    void getChildList_EmptyList() throws Exception {
        // 使用新的openid，确保没有孩子
        String newToken = jwtUtil.generateToken("new_user_openid_" + System.currentTimeMillis());

        // 执行测试 - 获取空的孩子列表
        mockMvc.perform(get("/v1/child/list")
                        .header("Authorization", "Bearer " + newToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.children").isArray())
                .andExpect(jsonPath("$.data.children").isEmpty())
                .andExpect(jsonPath("$.data.maxChildren").value(3));
    }

    @Test
    void getChildList_NoAuth_ShouldReturnUnauthorized() throws Exception {
        // 执行测试 - 没有Authorization头
        mockMvc.perform(get("/v1/child/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("请先登录"));
    }

    @Test
    void getChildList_InvalidToken_ShouldReturnError() throws Exception {
        String invalidToken = "invalid_token_format";

        // 执行测试 - 无效token，可能返回401或500
        mockMvc.perform(get("/v1/child/list")
                        .header("Authorization", "Bearer " + invalidToken))
                .andExpect(jsonPath("$.code").value(org.hamcrest.Matchers.anyOf(
                        org.hamcrest.Matchers.is(401),
                        org.hamcrest.Matchers.is(500))));
    }

    // ==================== Task-014: 切换激活孩子接口测试 ====================

    @Test
    void switchActiveChild_Success() throws Exception {
        String validToken = generateValidToken();

        // 先创建两个孩子
        mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"孩子一\",\"grade\":1,\"quizResults\":[true,true,false]}"))
                .andExpect(status().isOk());

        // 创建第二个孩子并获取其ID
        String response = mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"孩子二\",\"grade\":2,\"quizResults\":[true,false,true]}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // 从响应中提取childId
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        com.fasterxml.jackson.databind.JsonNode jsonNode = mapper.readTree(response);
        Long childId = jsonNode.path("data").path("childId").asLong();

        // 执行测试 - 切换激活孩子
        mockMvc.perform(post("/v1/child/switch/" + childId)
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.childId").value(childId))
                .andExpect(jsonPath("$.data.isActive").value(true));
    }

    @Test
    void switchActiveChild_ChildNotFound() throws Exception {
        String validToken = generateValidToken();

        // 执行测试 - 切换不存在的孩子
        mockMvc.perform(post("/v1/child/switch/99999")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("孩子档案不存在"));
    }

    @Test
    void switchActiveChild_NoAuth_ShouldReturnUnauthorized() throws Exception {
        // 执行测试 - 没有Authorization头
        mockMvc.perform(post("/v1/child/switch/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("请先登录"));
    }

    @Test
    void switchActiveChild_NotOwner_ShouldReturnForbidden() throws Exception {
        // 使用一个用户创建孩子
        String token1 = jwtUtil.generateToken("user1_openid_" + System.currentTimeMillis());
        String response = mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"用户1的孩子\",\"grade\":1,\"quizResults\":[true,true,false]}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        com.fasterxml.jackson.databind.JsonNode jsonNode = mapper.readTree(response);
        Long childId = jsonNode.path("data").path("childId").asLong();

        // 使用另一个用户尝试切换
        String token2 = jwtUtil.generateToken("user2_openid_" + System.currentTimeMillis());
        mockMvc.perform(post("/v1/child/switch/" + childId)
                        .header("Authorization", "Bearer " + token2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.message").value("无权操作该孩子档案"));
    }

    // ==================== Task-015: 更新孩子信息接口测试 ====================

    @Test
    void updateChild_Success() throws Exception {
        // 使用新的openid创建孩子
        String newToken = jwtUtil.generateToken("update_test_openid_" + System.currentTimeMillis());
        String response = mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + newToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"原始名字\",\"grade\":1,\"quizResults\":[true,true,false]}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        com.fasterxml.jackson.databind.JsonNode jsonNode = mapper.readTree(response);
        Long childId = jsonNode.path("data").path("childId").asLong();

        // 执行测试 - 更新孩子信息
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/v1/child/update")
                        .header("Authorization", "Bearer " + newToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"childId\":" + childId + ",\"name\":\"新名字\",\"dailyTarget\":25}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("新名字"))
                .andExpect(jsonPath("$.data.dailyTarget").value(25))
                .andExpect(jsonPath("$.data.gradeChanged").value(false));
    }

    @Test
    void updateChild_GradeChanged_ShouldReturnGradeChangedTrue() throws Exception {
        // 使用新的openid创建孩子
        String newToken = jwtUtil.generateToken("grade_change_openid_" + System.currentTimeMillis());
        String response = mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + newToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"测试孩子\",\"grade\":1,\"quizResults\":[true,true,false]}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        com.fasterxml.jackson.databind.JsonNode jsonNode = mapper.readTree(response);
        Long childId = jsonNode.path("data").path("childId").asLong();

        // 执行测试 - 修改年级
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/v1/child/update")
                        .header("Authorization", "Bearer " + newToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"childId\":" + childId + ",\"grade\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.grade").value(3))
                .andExpect(jsonPath("$.data.gradeChanged").value(true))
                .andExpect(jsonPath("$.data.difficulty").value("grade3_normal"));
    }

    @Test
    void updateChild_DailyTargetNotMultipleOf5_ShouldReturnBadRequest() throws Exception {
        // 使用新的openid创建孩子
        String newToken = jwtUtil.generateToken("daily_target_openid_" + System.currentTimeMillis());
        String response = mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + newToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"测试孩子\",\"grade\":1,\"quizResults\":[true,true,false]}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        com.fasterxml.jackson.databind.JsonNode jsonNode = mapper.readTree(response);
        Long childId = jsonNode.path("data").path("childId").asLong();

        // 执行测试 - dailyTarget不是5的倍数
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/v1/child/update")
                        .header("Authorization", "Bearer " + newToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"childId\":" + childId + ",\"dailyTarget\":23}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("每日目标必须是5的倍数"));
    }

    @Test
    void updateChild_DailyTargetOutOfRange_ShouldReturnBadRequest() throws Exception {
        // 使用新的openid创建孩子
        String newToken = jwtUtil.generateToken("daily_range_openid_" + System.currentTimeMillis());
        String response = mockMvc.perform(post("/v1/child/create")
                        .header("Authorization", "Bearer " + newToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"测试孩子\",\"grade\":1,\"quizResults\":[true,true,false]}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        com.fasterxml.jackson.databind.JsonNode jsonNode = mapper.readTree(response);
        Long childId = jsonNode.path("data").path("childId").asLong();

        // 执行测试 - dailyTarget小于10（DTO验证会返回400状态码）
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/v1/child/update")
                        .header("Authorization", "Bearer " + newToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"childId\":" + childId + ",\"dailyTarget\":5}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateChild_ChildNotFound_ShouldReturn404() throws Exception {
        String validToken = generateValidToken();

        // 执行测试 - 更新不存在的孩子
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/v1/child/update")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"childId\":99999,\"name\":\"新名字\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("孩子档案不存在"));
    }

    @Test
    void updateChild_NoAuth_ShouldReturnUnauthorized() throws Exception {
        // 执行测试 - 没有Authorization头
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/v1/child/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"childId\":1,\"name\":\"新名字\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("请先登录"));
    }
}
