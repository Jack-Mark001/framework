package com.example.framework.controller;

import com.example.framework.common.Result;
import com.example.framework.entity.Folder;
import com.example.framework.service.CacheService;
import com.example.framework.service.DocumentService;
import com.example.framework.service.FolderService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户统计控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/stats")
public class StatsController {
    
    @Autowired
    private DocumentService documentService;
    
    @Autowired
    private FolderService folderService;
    
    @Autowired
    private CacheService cacheService;
    
    /**
     * 获取用户统计数据（优化版：一次查询获取所有统计 + 缓存）
     */
    @GetMapping("/user-stats")
    public Result<Map<String, Object>> getUserStats(@RequestParam Long userId) {
        // 尝试从缓存获取
        String cacheKey = "user_stats_" + userId;
        Map<String, Object> cachedStats = cacheService.get(cacheKey);
        if (cachedStats != null) {
            return Result.success(cachedStats);
        }
        
        Map<String, Object> stats = new HashMap<>();
        
        // 获取用户的文档数量和总浏览量（使用一条SQL）
        QueryWrapper<com.example.framework.entity.Document> docQuery = new QueryWrapper<>();
        docQuery.select(
            "COUNT(*) as document_count",
            "COALESCE(SUM(view_count), 0) as total_views"
        );
        docQuery.eq("author_id", userId);
        
        try {
            java.util.List<Map<String, Object>> docResults = documentService.listMaps(docQuery);
            if (docResults != null && !docResults.isEmpty()) {
                Map<String, Object> row = docResults.get(0);
                stats.put("documentCount", toLong(getRowValue(row, "document_count")));
                stats.put("viewCount", toLong(getRowValue(row, "total_views")));
            } else {
                stats.put("documentCount", 0L);
                stats.put("viewCount", 0L);
            }
        } catch (Exception e) {
            log.error("统计文档数量失败 userId={}", userId, e);
            stats.put("documentCount", 0L);
            stats.put("viewCount", 0L);
        }
        
        // 获取文件夹数量（库未建 folder 表时不阻塞整个接口）
        long folderCount = 0L;
        try {
            QueryWrapper<Folder> folderQuery = new QueryWrapper<>();
            folderQuery.eq("owner_id", userId);
            folderCount = folderService.count(folderQuery);
        } catch (Exception e) {
            log.warn("统计文件夹数量失败（请执行 sql/patch_folder_schema.sql 补齐 folder 表） userId={}: {}",
                    userId, e.getMessage());
        }
        stats.put("folderCount", folderCount);
        
        // 收藏夹数量（暂时为0）
        stats.put("favoriteCount", 0L);
        
        // 存入缓存（2分钟过期）
        cacheService.put(cacheKey, stats, 2 * 60 * 1000);
        
        return Result.success(stats);
    }

    private static Object getRowValue(Map<String, Object> row, String key) {
        if (row.containsKey(key)) {
            return row.get(key);
        }
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey() != null && e.getKey().equalsIgnoreCase(key)) {
                return e.getValue();
            }
        }
        return null;
    }

    private static long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
