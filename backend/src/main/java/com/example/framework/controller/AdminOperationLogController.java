package com.example.framework.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.framework.common.Result;
import com.example.framework.entity.OperationLog;
import com.example.framework.security.SecurityUtils;
import com.example.framework.service.OperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * 系统操作日志（仅管理员）：全站用户行为审计与排障
 */
@Tag(name = "系统操作日志", description = "管理员查询 operation_log")
@RestController
@RequestMapping("/api/admin/operation-logs")
public class AdminOperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @Operation(summary = "分页查询操作日志")
    @GetMapping("/page")
    public Result<Page<OperationLog>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String ipAddress,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        if (!SecurityUtils.isAdmin()) {
            return Result.error(403, "仅管理员可查看系统操作日志");
        }
        Page<OperationLog> p = new Page<>(current, size);
        Page<OperationLog> result = operationLogService.pageAdmin(p, userId, userName, operationType, module, ipAddress, startTime, endTime);
        return Result.success(result);
    }
}
