package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.entity.User;
import com.example.framework.entity.UserProfile;
import com.example.framework.mapper.UserProfileMapper;
import com.example.framework.service.UserService;
import com.example.framework.service.UserProfileService;
import com.example.framework.util.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 用户资料Service实现类
 */
@Service
public class UserProfileServiceImpl extends ServiceImpl<UserProfileMapper, UserProfile> implements UserProfileService {
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @Autowired
    private UserService userService;
    
    @Override
    public UserProfile getUserProfile(Long userId) {
        QueryWrapper<UserProfile> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        UserProfile profile = this.getOne(queryWrapper);
        
        // 如果不存在，创建默认资料
        if (profile == null) {
            User user = userService.getById(userId);
            if (user != null) {
                profile = new UserProfile();
                profile.setUserId(userId);
                profile.setNickname(user.getUsername());
                profile.setGender(0);
                profile.setCreateTime(LocalDateTime.now());
                profile.setUpdateTime(LocalDateTime.now());
                this.save(profile);
            }
        }
        
        return profile;
    }
    
    @Override
    @Transactional
    public boolean updateUserProfile(UserProfile userProfile) {
        userProfile.setUpdateTime(LocalDateTime.now());
        return this.updateById(userProfile);
    }
    
    @Override
    public String uploadAvatar(Long userId, byte[] avatarData, String fileName) {
        try {
            // 生成唯一文件名
            String uniqueFileName = "avatar_" + userId + "_" + UUID.randomUUID() + ".jpg";
            
            // 存储文件
            String avatarPath = fileStorageService.storeFileBytes(avatarData, uniqueFileName);
            
            // 更新用户资料
            UserProfile profile = getUserProfile(userId);
            profile.setAvatar(avatarPath);
            this.updateUserProfile(profile);
            
            return avatarPath;
        } catch (IOException e) {
            throw new RuntimeException("头像上传失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    @Transactional
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userService.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证旧密码（需要加密后比较）
        String encryptedOldPassword = DigestUtils.md5DigestAsHex(oldPassword.getBytes(StandardCharsets.UTF_8));
        if (!user.getPassword().equals(encryptedOldPassword)) {
            throw new RuntimeException("原密码错误");
        }
        
        // 更新密码（需要加密）
        String encryptedNewPassword = DigestUtils.md5DigestAsHex(newPassword.getBytes(StandardCharsets.UTF_8));
        user.setPassword(encryptedNewPassword);
        user.setUpdateTime(LocalDateTime.now());
        boolean result = userService.updateById(user);
        
        if (result) {
            user.setLastPasswordChange(LocalDateTime.now());
            userService.updateById(user);
        }
        
        return result;
    }
    
    @Override
    @Transactional
    public boolean resetPassword(String token, String newPassword) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("password_reset_token", token);
        queryWrapper.gt("password_reset_expire", LocalDateTime.now());
        
        User user = userService.getOne(queryWrapper);
        if (user == null) {
            throw new RuntimeException("重置令牌无效或已过期");
        }
        
        // 更新密码（需要加密）
        String encryptedPassword = DigestUtils.md5DigestAsHex(newPassword.getBytes(StandardCharsets.UTF_8));
        user.setPassword(encryptedPassword);
        user.setPasswordResetToken(null);
        user.setPasswordResetExpire(null);
        user.setLastPasswordChange(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        return userService.updateById(user);
    }
    
    @Override
    public String generateResetToken(Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 生成token
        String token = UUID.randomUUID().toString().replace("-", "");
        
        // 设置过期时间（1小时）
        LocalDateTime expireTime = LocalDateTime.now().plusHours(1);
        
        user.setPasswordResetToken(token);
        user.setPasswordResetExpire(expireTime);
        user.setUpdateTime(LocalDateTime.now());
        userService.updateById(user);
        
        return token;
    }
}
