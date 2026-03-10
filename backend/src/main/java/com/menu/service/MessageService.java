package com.menu.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.menu.common.PageResult;
import com.menu.dto.MessageDTO;
import com.menu.entity.Message;
import com.menu.entity.User;
import com.menu.exception.BusinessException;
import com.menu.mapper.MessageMapper;
import com.menu.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService extends ServiceImpl<MessageMapper, Message> {
    
    private final MessageMapper messageMapper;
    private final UserMapper userMapper;
    
    @Transactional
    public Message createMessage(Long userId, MessageDTO messageDTO) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        Message message = new Message();
        message.setUserId(userId);
        message.setContent(messageDTO.getContent());
        message.setSender(user.getNickname() != null ? user.getNickname() : user.getUsername());
        message.setMood(messageDTO.getMood() != null ? messageDTO.getMood() : "normal");
        message.setIsRead(0);
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());
        
        messageMapper.insert(message);
        return message;
    }
    
    public PageResult<Message> getMessageList(int page, int size) {
        Page<Message> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Message::getCreatedAt);
        Page<Message> result = messageMapper.selectPage(pageParam, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }
    
    public int getUnreadCount() {
        return messageMapper.countUnread();
    }
    
    @Transactional
    public void markAsRead(Long id) {
        messageMapper.markAsRead(id);
    }
    
    @Transactional
    public void markAllAsRead() {
        messageMapper.markAllAsRead();
    }
    
    @Transactional
    public boolean deleteMessage(Long id) {
        return messageMapper.deleteById(id) > 0;
    }
}
