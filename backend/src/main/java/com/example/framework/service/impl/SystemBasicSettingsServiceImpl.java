package com.example.framework.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.dto.SystemBasicUpdateRequest;
import com.example.framework.dto.SystemBasicViewDto;
import com.example.framework.entity.SystemBasicSettings;
import com.example.framework.exception.BusinessException;
import com.example.framework.mapper.SystemBasicSettingsMapper;
import com.example.framework.security.SecurityUtils;
import com.example.framework.service.SystemBasicSettingsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class SystemBasicSettingsServiceImpl extends ServiceImpl<SystemBasicSettingsMapper, SystemBasicSettings>
        implements SystemBasicSettingsService {

    private static final int SINGLETON_ID = 1;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ensureRowExists() {
        SystemBasicSettings row = getById(SINGLETON_ID);
        if (row != null) {
            return;
        }
        SystemBasicSettings insert = new SystemBasicSettings();
        insert.setId(SINGLETON_ID);
        insert.setSystemName("文档管理系统");
        insert.setLogoUrl(null);
        insert.setNotice("");
        insert.setMaintenanceMode(0);
        save(insert);
    }

    @Override
    public SystemBasicViewDto getViewForCurrentApp() {
        try {
            ensureRowExists();
            SystemBasicSettings row = getById(SINGLETON_ID);
            if (row == null) {
                return defaultView();
            }
            return new SystemBasicViewDto(
                    row.getSystemName() != null ? row.getSystemName() : "文档管理系统",
                    row.getLogoUrl(),
                    row.getNotice() != null ? row.getNotice() : "",
                    row.getMaintenanceMode() != null && row.getMaintenanceMode() != 0
            );
        } catch (Throwable e) {
            log.warn("读取系统基础配置失败，已降级为默认空公告（请确认已执行 sql/patch_system_basic_settings.sql 或 init_complete 含 system_basic_settings）: {}",
                    e.toString());
            return defaultView();
        }
    }

    private static SystemBasicViewDto defaultView() {
        return new SystemBasicViewDto("文档管理系统", null, "", false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateByAdmin(SystemBasicUpdateRequest request) {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "仅管理员可修改系统基础配置");
        }
        ensureRowExists();
        SystemBasicSettings row = getById(SINGLETON_ID);
        if (row == null) {
            throw new BusinessException(500, "系统配置数据异常");
        }
        if (request.getSystemName() != null) {
            String name = request.getSystemName().trim();
            if (!name.isEmpty()) {
                row.setSystemName(name);
            }
        }
        if (request.getLogo() != null) {
            String logo = request.getLogo().trim();
            row.setLogoUrl(logo.isEmpty() ? null : logo);
        }
        if (request.getNotice() != null) {
            row.setNotice(request.getNotice().trim());
        }
        if (request.getMaintenanceMode() != null) {
            row.setMaintenanceMode(Boolean.TRUE.equals(request.getMaintenanceMode()) ? 1 : 0);
        }
        updateById(row);
    }
}
