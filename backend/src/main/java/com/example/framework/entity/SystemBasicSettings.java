package com.example.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统基础设置（表内固定仅 id=1 一行）
 */
@Data
@TableName("system_basic_settings")
public class SystemBasicSettings implements Serializable {

    @TableId(type = IdType.INPUT)
    private Integer id;

    @TableField("system_name")
    private String systemName;

    @TableField("logo_url")
    private String logoUrl;

    private String notice;

    @TableField("maintenance_mode")
    private Integer maintenanceMode;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
