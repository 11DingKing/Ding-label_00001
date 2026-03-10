package com.menu.controller;

import com.menu.common.PageResult;
import com.menu.common.Result;
import com.menu.dto.MessageDTO;
import com.menu.entity.Message;
import com.menu.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@Tag(name = "情侣留言", description = "情侣留言的增删改查")
@RestController
@RequestMapping("/api/message")
public class MessageController {
    
    private final MessageService messageService;
    
    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }
    
    @Operation(summary = "获取留言列表", description = "分页获取所有留言，包含发送者昵称和头像")
    @GetMapping("/list")
    public Result<PageResult<Message>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(messageService.getMessageList(page, pageSize));
    }
    
    @Operation(summary = "获取未读消息数", description = "获取当前用户未读的消息数量")
    @GetMapping("/unread")
    public Result<Integer> getUnreadCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(messageService.getUnreadCount(userId));
    }
    
    @Operation(summary = "发送留言", description = "发送一条新的情侣留言")
    @PostMapping("/send")
    public Result<Void> send(@Valid @RequestBody MessageDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        messageService.saveMessage(dto, userId);
        return Result.success();
    }
    
    @Operation(summary = "标记已读", description = "将所有未读消息标记为已读")
    @PutMapping("/mark-read")
    public Result<Void> markAllAsRead(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        messageService.markAllAsRead(userId);
        return Result.success();
    }
    
    @Operation(summary = "删除留言", description = "管理员可删除所有留言，普通用户只能删除自己的")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "留言ID") @PathVariable Long id,
                               HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        messageService.deleteMessage(id, userId, role);
        return Result.success();
    }
}
