package com.example.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志实体类
 */
@Data
@TableName("operation_log")
public class OperationLog implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 操作用户ID
     */
    private Long userId;
    
    /**
     * 操作用户名
     */
    private String userName;
    
    /**
     * 操作类型: LOGIN/LOGOUT/UPLOAD/DELETE/UPDATE/SHARE/PERMISSION_CHANGE等
     */
    private String operationType;
    
    /**
     * 操作模块: DOCUMENT/FOLDER/USER/SYSTEM等
     */
    private String module;
    
    /**
     * 目标对象ID（文档ID、用户ID等）
     */
    private Long targetId;
    
    /**
     * 目标对象名称
     */
    private String targetName;
    
    /**
     * 操作描述
     */
    private String description;
    
    /**
     * 请求方法: GET/POST/PUT/DELETE
     */
    private String requestMethod;
    
    /**
     * 请求URL
     */
    private String requestUrl;
    
    /**
     * IP地址
     */
    private String ipAddress;
    
    /**
     * 用户代理
     */
    private String userAgent;
    
    /**
     * 执行时间（毫秒）
     */
    private Integer executionTime;
    
    /**
     * 操作状态: 1-成功, 0-失败
     */
    private Integer status;
    
    /**
     * 错误信息（失败时）
     */
    private String errorMessage;
    
    /**
     * 额外数据（JSON格式）
     */
    private String extraData;
    
    /**
     * 操作时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
