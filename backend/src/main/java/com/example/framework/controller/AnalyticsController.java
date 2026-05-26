package com.example.framework.controller;

import com.example.framework.common.Result;
import com.example.framework.service.DocumentAccessLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 数据分析控制器
 */
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    
    @Autowired
    private DocumentAccessLogService documentAccessLogService;
    
    /**
     * 获取文档统计数据
     */
    @GetMapping("/document-stats")
    public Result<Map<String, Object>> getDocumentStatistics() {
        Map<String, Object> stats = documentAccessLogService.getDocumentStatistics();
        return Result.success(stats);
    }
    
    /**
     * 获取用户活跃度统计
     */
    @GetMapping("/user-activity")
    public Result<Map<String, Object>> getUserActivityStatistics() {
        Map<String, Object> stats = documentAccessLogService.getUserActivityStatistics();
        return Result.success(stats);
    }
    
    /**
     * 获取每日上传量统计
     */
    @GetMapping("/daily-uploads")
    public Result<Map<String, Object>> getDailyUploadStatistics() {
        Map<String, Object> stats = documentAccessLogService.getDailyUploadStatistics();
        return Result.success(stats);
    }
    
    /**
     * 获取用户活跃度按天统计
     */
    @GetMapping("/user-activity-by-day")
    public Result<List<Map<String, Object>>> getUserActivityByDay() {
        List<Map<String, Object>> stats = documentAccessLogService.getUserActivityByDay();
        return Result.success(stats);
    }
}
