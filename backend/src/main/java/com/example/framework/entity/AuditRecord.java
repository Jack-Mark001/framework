package com.example.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审核记录实体类
 */
@Data
@TableName("audit_record")
public class AuditRecord implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 文档ID
     */
    private Long documentId;
    
    /**
     * 审核人ID
     */
    private Long auditorId;
    
    /**
     * 审核人姓名
     */
    private String auditorName;
    
    /**
     * 审核动作（submit提交, approve通过, reject拒绝）
     */
    private String action;
    
    /**
     * 审核意见/拒绝原因
     */
    private String comment;
    
    /**
     * 审核前状态
     */
    private String beforeStatus;
    
    /**
     * 审核后状态
     */
    private String afterStatus;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
