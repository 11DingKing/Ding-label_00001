package com.menu.controller;

import com.menu.common.PageResult;
import com.menu.common.Result;
import com.menu.dto.MessageDTO;
import com.menu.entity.Message;
import com.menu.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {
    
    private final MessageService messageService;
    
    @PostMapping
    public Result<Message> createMessage(@Valid @RequestBody MessageDTO messageDTO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Message message = messageService.createMessage(userId, messageDTO);
        return Result.success(message, "留言发布成功！💌");
    }
    
    @GetMapping
    public Result<PageResult<Message>> getMessages(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<Message> result = messageService.getMessageList(page, size);
        return Result.success(result);
    }
    
    @GetMapping("/unread")
    public Result<Map<String, Integer>> getUnreadCount() {
        int count = messageService.getUnreadCount();
        return Result.success(Map.of("count", count));
    }
    
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        messageService.markAsRead(id);
        return Result.success(null, "已标记为已读");
    }
    
    @PutMapping("/read-all")
    public Result<Void> markAllAsRead() {
        messageService.markAllAsRead();
        return Result.success(null, "全部已标记为已读");
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteMessage(@PathVariable Long id) {
        boolean deleted = messageService.deleteMessage(id);
        if (deleted) {
            return Result.success(null, "删除成功");
        }
        return Result.error("删除失败");
    }
}
