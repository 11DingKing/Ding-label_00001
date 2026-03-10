package com.menu.service;

import com.menu.common.PageResult;
import com.menu.dto.MessageDTO;
import com.menu.entity.Message;
import com.menu.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class MessageServiceTest {

    @Autowired
    private MessageService messageService;

    @Test
    public void testCreateMessage() {
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setContent("测试创建留言");
        messageDTO.setMood("sweet");
        
        Message message = messageService.createMessage(2L, messageDTO);
        
        assertNotNull(message);
        assertEquals("测试创建留言", message.getContent());
        assertEquals("sweet", message.getMood());
        assertEquals(0, message.getIsRead());
        assertNotNull(message.getSender());
    }

    @Test
    public void testCreateMessageWithInvalidUser() {
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setContent("测试无效用户");
        
        assertThrows(BusinessException.class, () -> {
            messageService.createMessage(999L, messageDTO);
        });
    }

    @Test
    public void testGetMessageList() {
        // 创建测试留言
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setContent("测试分页查询");
        messageService.createMessage(2L, messageDTO);
        
        PageResult<Message> result = messageService.getMessageList(1, 10);
        
        assertNotNull(result);
        assertTrue(result.getTotal() > 0);
        assertFalse(result.getRecords().isEmpty());
    }

    @Test
    public void testGetUnreadCount() {
        int count = messageService.getUnreadCount();
        assertTrue(count >= 0);
    }

    @Test
    public void testMarkAsRead() {
        // 创建未读留言
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setContent("测试标记已读");
        Message message = messageService.createMessage(2L, messageDTO);
        
        messageService.markAsRead(message.getId());
        
        // 验证已读
        Message updated = messageService.getById(message.getId());
        assertEquals(1, updated.getIsRead());
    }

    @Test
    public void testDeleteMessage() {
        // 创建测试留言
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setContent("测试删除留言");
        Message message = messageService.createMessage(2L, messageDTO);
        
        boolean deleted = messageService.deleteMessage(message.getId());
        
        assertTrue(deleted);
        assertNull(messageService.getById(message.getId()));
    }
}
