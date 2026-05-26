package com.example.framework.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SystemBasicUpdateRequest {

    @Size(max = 200, message = "系统名称过长")
    private String systemName;

    @Size(max = 512, message = "Logo 地址过长")
    private String logo;

    @Size(max = 8000, message = "公告内容过长")
    private String notice;

    private Boolean maintenanceMode;
}
