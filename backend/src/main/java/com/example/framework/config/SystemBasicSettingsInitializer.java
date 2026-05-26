package com.example.framework.config;

import com.example.framework.service.SystemBasicSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 确保 system_basic_settings 存在 id=1 默认行，避免首次接口 500
 */
@Component
@Order(100)
@RequiredArgsConstructor
public class SystemBasicSettingsInitializer implements ApplicationRunner {

    private final SystemBasicSettingsService systemBasicSettingsService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            systemBasicSettingsService.ensureRowExists();
        } catch (Exception e) {
            // 表尚未创建时仅记录，部署执行 SQL 后即可恢复
            org.slf4j.LoggerFactory.getLogger(SystemBasicSettingsInitializer.class)
                    .warn("初始化系统基础配置失败（若尚未执行 patch_system_basic_settings.sql 可忽略）: {}", e.getMessage());
        }
    }
}
