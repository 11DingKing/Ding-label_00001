package com.menu.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.menu.config.JwtUtil;
import com.menu.dto.MessageDTO;
import com.menu.entity.Message;
import com.menu.service.MessageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private MessageService messageService;

    @Test
    public void testCreateMessage() throws Exception {
        String token = jwtUtil.generateToken(2L, "girlfriend");
        
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setContent("测试留言内容");
        messageDTO.setMood("happy");

        mockMvc.perform(post("/api/messages")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content").value("测试留言内容"));
    }

    @Test
    public void testCreateMessageWithEmptyContent() throws Exception {
        String token = jwtUtil.generateToken(2L, "girlfriend");
        
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setContent("");

        mockMvc.perform(post("/api/messages")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetMessages() throws Exception {
        String token = jwtUtil.generateToken(2L, "girlfriend");
        
        mockMvc.perform(get("/api/messages")
                .header("Authorization", "Bearer " + token)
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").exists());
    }

    @Test
    public void testGetUnreadCount() throws Exception {
        String token = jwtUtil.generateToken(2L, "girlfriend");
        
        mockMvc.perform(get("/api/messages/unread")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.count").exists());
    }

    @Test
    public void testMarkAsRead() throws Exception {
        String token = jwtUtil.generateToken(2L, "girlfriend");
        
        // 先创建一条留言
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setContent("测试标记已读");
        Message message = messageService.createMessage(2L, messageDTO);

        mockMvc.perform(put("/api/messages/" + message.getId() + "/read")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    public void testDeleteMessage() throws Exception {
        String token = jwtUtil.generateToken(2L, "girlfriend");
        
        // 先创建一条留言
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setContent("测试删除留言");
        Message message = messageService.createMessage(2L, messageDTO);

        mockMvc.perform(delete("/api/messages/" + message.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
