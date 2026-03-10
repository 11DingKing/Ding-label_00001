package com.menu.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.menu.common.PageResult;
import com.menu.dto.MessageDTO;
import com.menu.entity.Message;
import com.menu.exception.BusinessException;
import com.menu.mapper.MessageMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MessageService extends ServiceImpl<MessageMapper, Message> {
    
    private final MessageMapper messageMapper;
    
    public MessageService(MessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }
    
    public PageResult<Message> getMessageList(int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<Message> list = messageMapper.selectMessageList(offset, pageSize);
        int total = messageMapper.selectTotalCount();
        return PageResult.of(list, total, page, pageSize);
    }
    
    public int getUnreadCount(Long userId) {
        return messageMapper.selectUnreadCount(userId);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void saveMessage(MessageDTO dto, Long userId) {
        Message message = new Message();
        message.setUserId(userId);
        message.setContent(dto.getContent());
        message.setMood(dto.getMood());
        message.setIsRead(0);
        message.setStatus(1);
        save(message);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead(Long userId) {
        messageMapper.markAllAsRead(userId);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void deleteMessage(Long id, Long userId, Integer role) {
        Message message = getById(id);
        if (message == null || message.getStatus() == 0) {
            throw new BusinessException("留言不存在");
        }
        // 管理员可以删除所有留言，普通用户只能删除自己的留言
        if (role != 1 && !message.getUserId().equals(userId)) {
            throw new BusinessException("无权限删除该留言");
        }
        message.setStatus(0);
        updateById(message);
    }
}
