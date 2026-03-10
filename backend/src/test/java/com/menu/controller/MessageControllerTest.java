package com.menu.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.menu.config.JwtUtil;
import com.menu.dto.MessageDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("情侣留言接口测试")
class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtUtil jwtUtil;

    private String adminToken;
    private String userToken;
    private String user2Token;

    @BeforeEach
    void setUp() {
        adminToken = "Bearer " + jwtUtil.generateToken(1L, "admin", 1);
        userToken = "Bearer " + jwtUtil.generateToken(2L, "girlfriend", 0);
        user2Token = "Bearer " + jwtUtil.generateToken(3L, "boyfriend", 0);
    }

    @Test
    @DisplayName("发送留言成功")
    void testSendMessageSuccess() throws Exception {
        MessageDTO dto = new MessageDTO();
        dto.setContent("亲爱的，今天想你了！");
        dto.setMood("love");

        mockMvc.perform(post("/api/message/send")
                .header("Authorization", userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("发送留言失败 - 内容为空")
    void testSendMessageFailEmptyContent() throws Exception {
        MessageDTO dto = new MessageDTO();
        dto.setContent("");

        mockMvc.perform(post("/api/message/send")
                .header("Authorization", userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("发送留言失败 - 内容过长")
    void testSendMessageFailContentTooLong() throws Exception {
        MessageDTO dto = new MessageDTO();
        dto.setContent("a".repeat(501));

        mockMvc.perform(post("/api/message/send")
                .header("Authorization", userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("获取留言列表")
    void testGetMessageList() throws Exception {
        // 先发送一条留言
        MessageDTO dto = new MessageDTO();
        dto.setContent("测试获取留言列表");
        dto.setMood("happy");

        mockMvc.perform(post("/api/message/send")
                .header("Authorization", userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)));

        // 获取列表
        mockMvc.perform(get("/api/message/list")
                .header("Authorization", userToken)
                .param("page", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.total").exists());
    }

    @Test
    @DisplayName("获取未读消息数")
    void testGetUnreadCount() throws Exception {
        // 用另一个用户发送留言
        MessageDTO dto = new MessageDTO();
        dto.setContent("这是一条新消息");
        dto.setMood("normal");

        mockMvc.perform(post("/api/message/send")
                .header("Authorization", user2Token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)));

        // 获取未读消息数
        mockMvc.perform(get("/api/message/unread")
                .header("Authorization", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("标记全部已读")
    void testMarkAllAsRead() throws Exception {
        // 用另一个用户发送留言
        MessageDTO dto = new MessageDTO();
        dto.setContent("测试标记已读");
        dto.setMood("happy");

        mockMvc.perform(post("/api/message/send")
                .header("Authorization", user2Token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)));

        // 标记全部已读
        mockMvc.perform(put("/api/message/mark-read")
                .header("Authorization", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("删除自己的留言")
    void testDeleteOwnMessage() throws Exception {
        // 先发送一条留言
        MessageDTO dto = new MessageDTO();
        dto.setContent("待删除的留言");
        dto.setMood("normal");

        mockMvc.perform(post("/api/message/send")
                .header("Authorization", userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)));

        // 获取留言列表获取ID
        String response = mockMvc.perform(get("/api/message/list")
                .header("Authorization", userToken)
                .param("page", "1")
                .param("pageSize", "10"))
                .andReturn().getResponse().getContentAsString();

        // 解析响应获取第一条留言的ID
        com.jayway.jsonpath.JsonPath jsonPath = com.jayway.jsonpath.JsonPath.compile("$.data.records[0].id");
        Number messageIdNum = jsonPath.read(response);
        Long messageId = messageIdNum.longValue();

        // 删除留言
        mockMvc.perform(delete("/api/message/" + messageId)
                .header("Authorization", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("管理员删除任意留言")
    void testAdminDeleteMessage() throws Exception {
        // 普通用户发送留言
        MessageDTO dto = new MessageDTO();
        dto.setContent("管理员可以删除这条留言");
        dto.setMood("normal");

        mockMvc.perform(post("/api/message/send")
                .header("Authorization", userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)));

        // 获取留言列表获取ID
        String response = mockMvc.perform(get("/api/message/list")
                .header("Authorization", adminToken)
                .param("page", "1")
                .param("pageSize", "10"))
                .andReturn().getResponse().getContentAsString();

        // 解析响应获取第一条留言的ID
        com.jayway.jsonpath.JsonPath jsonPath = com.jayway.jsonpath.JsonPath.compile("$.data.records[0].id");
        Number messageIdNum = jsonPath.read(response);
        Long messageId = messageIdNum.longValue();

        // 管理员删除
        mockMvc.perform(delete("/api/message/" + messageId)
                .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("未登录访问留言接口")
    void testUnauthorizedAccess() throws Exception {
        mockMvc.perform(get("/api/message/list"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/message/send"))
                .andExpect(status().isUnauthorized());
    }
}
