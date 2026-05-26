package com.example.framework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 系统基础配置（前后端通用形状：与后台「基础配置」表单字段一致）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemBasicViewDto {

    private String systemName;
    /** 与前端表单字段 logo 对齐 */
    private String logo;
    private String notice;
    private Boolean maintenanceMode;
}
