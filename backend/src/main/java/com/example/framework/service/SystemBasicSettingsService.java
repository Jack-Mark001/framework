package com.example.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.dto.SystemBasicUpdateRequest;
import com.example.framework.dto.SystemBasicViewDto;
import com.example.framework.entity.SystemBasicSettings;

public interface SystemBasicSettingsService extends IService<SystemBasicSettings> {

    void ensureRowExists();

    SystemBasicViewDto getViewForCurrentApp();

    void updateByAdmin(SystemBasicUpdateRequest request);
}
