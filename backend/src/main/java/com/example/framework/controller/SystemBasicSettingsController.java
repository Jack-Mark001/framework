package com.example.framework.controller;

import com.example.framework.common.Result;
import com.example.framework.dto.SystemBasicUpdateRequest;
import com.example.framework.dto.SystemBasicViewDto;
import com.example.framework.security.SecurityUtils;
import com.example.framework.service.SystemBasicSettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统基础配置（公告、名称等）
 */
@Tag(name = "系统配置")
@RestController
public class SystemBasicSettingsController {

    @Autowired
    private SystemBasicSettingsService systemBasicSettingsService;

    @Operation(summary = "获取系统基础配置（登录用户可读，用于首页公告等）")
    @GetMapping("/api/system/basic")
    public Result<SystemBasicViewDto> getBasic() {
        SecurityUtils.requireUserId();
        return Result.success(systemBasicSettingsService.getViewForCurrentApp());
    }

    @Operation(summary = "更新系统基础配置（仅管理员）")
    @PutMapping("/api/admin/system/basic")
    public Result<SystemBasicViewDto> updateBasic(@Valid @RequestBody SystemBasicUpdateRequest request) {
        SecurityUtils.requireUserId();
        systemBasicSettingsService.updateByAdmin(request);
        return Result.success(systemBasicSettingsService.getViewForCurrentApp());
    }
}
