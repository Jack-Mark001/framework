package com.example.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文件夹权限实体类
 */
@Data
@TableName("folder_permission")
public class FolderPermission implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 文件夹ID
     */
    private Long folderId;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 权限类型: read-只读, write-读写, admin-管理员
     */
    private String permissionType;
    
    /**
     * 授权人ID
     */
    private Long grantedBy;
    
    /**
     * 是否可继承: 0-否, 1-是（子文件夹和文档继承此权限）
     */
    private Integer inheritable;
    
    /**
     * 过期时间，NULL表示永久
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
