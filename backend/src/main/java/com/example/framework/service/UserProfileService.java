package com.example.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.entity.UserProfile;

/**
 * 用户资料Service接口
 */
public interface UserProfileService extends IService<UserProfile> {
    
    /**
     * 获取用户资料
     */
    UserProfile getUserProfile(Long userId);
    
    /**
     * 更新用户资料
     */
    boolean updateUserProfile(UserProfile userProfile);
    
    /**
     * 上传头像
     */
    String uploadAvatar(Long userId, byte[] avatarData, String fileName);
    
    /**
     * 修改密码
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword);
    
    /**
     * 重置密码（通过token）
     */
    boolean resetPassword(String token, String newPassword);
    
    /**
     * 生成密码重置令牌
     */
    String generateResetToken(Long userId);
}
