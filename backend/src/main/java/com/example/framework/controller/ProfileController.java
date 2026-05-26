package com.example.framework.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.framework.common.Result;
import com.example.framework.entity.Message;
import com.example.framework.entity.User;
import com.example.framework.entity.UserProfile;
import com.example.framework.security.SecurityUtils;
import com.example.framework.service.MessageService;
import com.example.framework.service.UserService;
import com.example.framework.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * 个人中心控制器
 */
@Tag(name = "个人中心", description = "用户资料、消息管理等")
@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    
    @Autowired
    private UserProfileService userProfileService;
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 获取当前用户资料
     */
    @Operation(summary = "获取用户资料")
    @GetMapping("/me")
    public Result<UserProfile> getMyProfile(@RequestParam Long userId) {
        Long actorId = SecurityUtils.requireUserId();
        if (!actorId.equals(userId)) {
            User actor = userService.getById(actorId);
            if (actor == null || !"admin".equals(actor.getRole())) {
                return Result.error(403, "无权查看其他用户的资料");
            }
        }

        UserProfile profile = userProfileService.getUserProfile(userId);
        return Result.success(profile);
    }
    
    /**
     * 更新用户资料
     */
    @Operation(summary = "更新用户资料")
    @PutMapping("/me")
    public Result<Boolean> updateMyProfile(@RequestBody UserProfile profile) {
        Long actorId = SecurityUtils.requireUserId();
        if (!actorId.equals(profile.getUserId())) {
            User actor = userService.getById(actorId);
            if (actor == null || !"admin".equals(actor.getRole())) {
                return Result.error(403, "无权修改其他用户的资料");
            }
        }

        boolean result = userProfileService.updateUserProfile(profile);
        return Result.success(result);
    }
    
    /**
     * 上传头像
     */
    @Operation(summary = "上传头像")
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(
            @RequestParam Long userId,
            @RequestParam("file") MultipartFile file) {
        Long actorId = SecurityUtils.requireUserId();
        if (!actorId.equals(userId)) {
            return Result.error(403, "无权上传其他用户的头像");
        }

        try {
            String avatarPath = userProfileService.uploadAvatar(
                    userId, 
                    file.getBytes(), 
                    file.getOriginalFilename()
            );
            return Result.success(avatarPath);
        } catch (IOException e) {
            return Result.error(500, "头像上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 修改密码
     */
    @Operation(summary = "修改密码")
    @PostMapping("/change-password")
    public Result<Boolean> changePassword(
            @RequestParam Long userId,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        Long actorId = SecurityUtils.requireUserId();
        if (!actorId.equals(userId)) {
            return Result.error(403, "无权修改其他用户的密码");
        }

        try {
            boolean result = userProfileService.changePassword(userId, oldPassword, newPassword);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }
    
    /**
     * 生成密码重置令牌
     */
    @Operation(summary = "生成密码重置令牌")
    @PostMapping("/reset-token")
    public Result<String> generateResetToken(@RequestParam Long userId) {
        if (!SecurityUtils.isAdmin()) {
            return Result.error(403, "需要管理员权限");
        }
        try {
            String token = userProfileService.generateResetToken(userId);
            return Result.success(token);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }
    
    /**
     * 重置密码
     */
    @Operation(summary = "重置密码")
    @PostMapping("/reset-password")
    public Result<Boolean> resetPassword(
            @RequestParam String token,
            @RequestParam String newPassword) {
        try {
            boolean result = userProfileService.resetPassword(token, newPassword);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }
    
    /**
     * 获取我的消息列表
     */
    @Operation(summary = "获取消息列表")
    @GetMapping("/messages")
    public Result<Page<Message>> getMyMessages(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Boolean isRead) {
        Long actorId = SecurityUtils.requireUserId();
        if (!actorId.equals(userId) && !SecurityUtils.isAdmin()) {
            return Result.error(403, "无权查看他人消息");
        }
        Page<Message> messages = messageService.getUserMessages(userId, current, size, isRead);
        return Result.success(messages);
    }
    
    /**
     * 获取未读消息数量
     */
    @Operation(summary = "获取未读消息数")
    @GetMapping("/messages/unread-count")
    public Result<Map<String, Object>> getUnreadCount(@RequestParam Long userId) {
        Long actorId = SecurityUtils.requireUserId();
        if (!actorId.equals(userId) && !SecurityUtils.isAdmin()) {
            return Result.error(403, "无权查看他人消息统计");
        }
        Map<String, Object> count = messageService.getUnreadCount(userId);
        return Result.success(count);
    }
    
    /**
     * 标记消息为已读
     */
    @Operation(summary = "标记消息已读")
    @PostMapping("/messages/{id}/read")
    public Result<Boolean> markAsRead(
            @PathVariable Long id,
            @RequestParam Long userId) {
        Long actorId = SecurityUtils.requireUserId();
        if (!actorId.equals(userId) && !SecurityUtils.isAdmin()) {
            return Result.error(403, "无权操作他人消息");
        }
        boolean result = messageService.markAsRead(id, userId);
        return Result.success(result);
    }
    
    /**
     * 全部标记已读
     */
    @Operation(summary = "全部标记已读")
    @PostMapping("/messages/read-all")
    public Result<Boolean> markAllAsRead(@RequestParam Long userId) {
        Long actorId = SecurityUtils.requireUserId();
        if (!actorId.equals(userId) && !SecurityUtils.isAdmin()) {
            return Result.error(403, "无权操作他人消息");
        }
        boolean result = messageService.markAllAsRead(userId);
        return Result.success(result);
    }
    
    /**
     * 删除消息
     */
    @Operation(summary = "删除消息")
    @DeleteMapping("/messages/{id}")
    public Result<Boolean> deleteMessage(
            @PathVariable Long id,
            @RequestParam Long userId) {
        Long actorId = SecurityUtils.requireUserId();
        if (!actorId.equals(userId) && !SecurityUtils.isAdmin()) {
            return Result.error(403, "无权操作他人消息");
        }
        boolean result = messageService.deleteMessage(id, userId);
        return Result.success(result);
    }
}
