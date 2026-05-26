package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.entity.Document;
import com.example.framework.entity.DocumentAccessLog;
import com.example.framework.mapper.DocumentAccessLogMapper;
import com.example.framework.mapper.DocumentMapper;
import com.example.framework.mapper.UserMapper;
import com.example.framework.service.DocumentAccessLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
public class DocumentAccessLogServiceImpl extends ServiceImpl<DocumentAccessLogMapper, DocumentAccessLog> implements DocumentAccessLogService {
    
    @Autowired
    private DocumentMapper documentMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public void logAccess(Long documentId, Long userId, String userName, String action, String ipAddress) {
        DocumentAccessLog log = new DocumentAccessLog();
        log.setDocumentId(documentId);
        log.setUserId(userId);
        log.setUserName(userName);
        log.setAction(action);
        log.setIpAddress(ipAddress);
        save(log);
    }
    
    @Override
    public Map<String, Object> getDocumentStatistics() {
        try {
            Map<String, Object> stats = new HashMap<>();

            QueryWrapper<DocumentAccessLog> queryWrapper = new QueryWrapper<>();
            queryWrapper.select(
                    "SUM(CASE WHEN action = 'download' THEN 1 ELSE 0 END) as total_downloads",
                    "SUM(CASE WHEN action = 'view' THEN 1 ELSE 0 END) as total_views"
            );

            List<Map<String, Object>> resultList = this.listMaps(queryWrapper);
            if (resultList != null && !resultList.isEmpty()) {
                Map<String, Object> row = resultList.get(0);
                stats.put("totalDownloads", toLong(row.get("total_downloads")));
                stats.put("totalViews", toLong(row.get("total_views")));
            } else {
                stats.put("totalDownloads", 0L);
                stats.put("totalViews", 0L);
            }

            stats.put("totalDocuments", documentMapper.selectCount(null));

            QueryWrapper<Document> todayDoc = new QueryWrapper<>();
            todayDoc.ge("create_time", LocalDate.now().atStartOfDay());
            stats.put("todayUploads", documentMapper.selectCount(todayDoc));

            QueryWrapper<Document> weekDoc = new QueryWrapper<>();
            weekDoc.ge("create_time", LocalDate.now().minusDays(7).atStartOfDay());
            stats.put("weekUploads", documentMapper.selectCount(weekDoc));

            // 获取文档分类统计
            stats.put("categoryStats", getCategoryStatistics());

            // 获取热门文档排行
            stats.put("hotDocuments", getHotDocuments(5));

            return stats;
        } catch (Exception e) {
            log.warn("文档统计查询失败（缺少 document_access_log 或未建库？执行 sql/patch_document_access_log.sql）: {}", e.getMessage());
            return fallbackDocumentStatistics();
        }
    }

    private Map<String, Object> fallbackDocumentStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDownloads", 0L);
        stats.put("totalViews", 0L);
        stats.put("todayUploads", 0L);
        stats.put("weekUploads", 0L);
        stats.put("totalDocuments", 0L);
        try {
            stats.put("totalDocuments", documentMapper.selectCount(null));
            QueryWrapper<Document> todayDoc = new QueryWrapper<>();
            todayDoc.ge("create_time", LocalDate.now().atStartOfDay());
            stats.put("todayUploads", documentMapper.selectCount(todayDoc));
            QueryWrapper<Document> weekDoc = new QueryWrapper<>();
            weekDoc.ge("create_time", LocalDate.now().minusDays(7).atStartOfDay());
            stats.put("weekUploads", documentMapper.selectCount(weekDoc));
        } catch (Exception ignored) {
            // 文档表也不可用时保持 0
        }
        return stats;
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
    
    @Override
    public Map<String, Object> getUserActivityStatistics() {
        Map<String, Object> stats = new HashMap<>();
        try {
            long totalUsers = userMapper.selectCount(null);
            stats.put("totalUsers", totalUsers);

            QueryWrapper<DocumentAccessLog> activeQuery = new QueryWrapper<>();
            activeQuery.select("COUNT(DISTINCT user_id) as active_count");
            activeQuery.ge("create_time", LocalDate.now().minusDays(7).atStartOfDay());

            List<Map<String, Object>> resultList = this.listMaps(activeQuery);
            if (resultList != null && !resultList.isEmpty()) {
                Map<String, Object> row = resultList.get(0);
                stats.put("activeUsers", toLong(row.get("active_count")));
            } else {
                stats.put("activeUsers", 0L);
            }
        } catch (Exception e) {
            log.warn("用户活跃度统计失败（缺少 document_access_log？执行 sql/patch_document_access_log.sql）: {}", e.getMessage());
            stats.put("totalUsers", safeUserCount());
            stats.put("activeUsers", 0L);
        }
        return stats;
    }

    private long safeUserCount() {
        try {
            return userMapper.selectCount(null);
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * 获取用户活跃度按天统计
     */
    @Override
    public List<Map<String, Object>> getUserActivityByDay() {
        List<Map<String, Object>> result = new ArrayList<>();
        try {
            // 查询近7天的活跃用户数和新用户数
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
            
            for (int i = 6; i >= 0; i--) {
                LocalDate date = LocalDate.now().minusDays(i);
                String displayDate = date.format(formatter);
                
                long activeCount = 0;
                long newCount = 0;
                
                try {
                    // 活跃用户数（有访问记录的用户）
                    QueryWrapper<DocumentAccessLog> activeQuery = new QueryWrapper<>();
                    activeQuery.select("COUNT(DISTINCT user_id) as active_count");
                    activeQuery.ge("create_time", date.atStartOfDay());
                    activeQuery.lt("create_time", date.plusDays(1).atStartOfDay());
                    
                    List<Map<String, Object>> activeResult = this.listMaps(activeQuery);
                    if (activeResult != null && !activeResult.isEmpty()) {
                        activeCount = toLong(activeResult.get(0).get("active_count"));
                    }
                } catch (Exception e) {
                    log.debug("查询活跃用户失败（可能缺少document_access_log表）: {}", e.getMessage());
                    activeCount = 0;
                }
                
                try {
                    // 新用户数（当天注册的用户）
                    QueryWrapper<com.example.framework.entity.User> newUserQuery = new QueryWrapper<>();
                    newUserQuery.select("COUNT(*) as new_count");
                    newUserQuery.ge("create_time", date.atStartOfDay());
                    newUserQuery.lt("create_time", date.plusDays(1).atStartOfDay());
                    
                    List<Map<String, Object>> newUserResult = userMapper.selectMaps(newUserQuery);
                    if (newUserResult != null && !newUserResult.isEmpty()) {
                        newCount = toLong(newUserResult.get(0).get("new_count"));
                    }
                } catch (Exception e) {
                    log.debug("查询新用户失败: {}", e.getMessage());
                    newCount = 0;
                }
                
                Map<String, Object> dayStat = new HashMap<>();
                dayStat.put("date", displayDate);
                dayStat.put("activeCount", activeCount);
                dayStat.put("newCount", newCount);
                result.add(dayStat);
            }
        } catch (Exception e) {
            log.error("用户活跃度按天统计失败: {}", e.getMessage(), e);
        }
        return result;
    }

    /**
     * 获取文档分类统计
     */
    private List<Map<String, Object>> getCategoryStatistics() {
        List<Map<String, Object>> result = new ArrayList<>();
        try {
            QueryWrapper<Document> query = new QueryWrapper<>();
            query.select("category", "COUNT(*) as count");
            query.groupBy("category");
            query.orderByDesc("count");
            
            List<Map<String, Object>> dbResults = documentMapper.selectMaps(query);
            
            if (dbResults != null && !dbResults.isEmpty()) {
                for (Map<String, Object> row : dbResults) {
                    Map<String, Object> category = new HashMap<>();
                    category.put("category", row.get("category") != null ? row.get("category") : "未分类");
                    category.put("count", toLong(row.get("count")));
                    result.add(category);
                }
            }
        } catch (Exception e) {
            log.warn("文档分类统计失败: {}", e.getMessage());
        }
        return result;
    }

    /**
     * 获取热门文档排行
     */
    private List<Map<String, Object>> getHotDocuments(int limit) {
        List<Map<String, Object>> result = new ArrayList<>();
        try {
            QueryWrapper<Document> query = new QueryWrapper<>();
            query.select("id", "title", "view_count");
            query.orderByDesc("view_count");
            query.last("LIMIT " + limit);
            
            List<Document> documents = documentMapper.selectList(query);
            
            if (documents != null && !documents.isEmpty()) {
                for (Document doc : documents) {
                    Map<String, Object> hotDoc = new HashMap<>();
                    hotDoc.put("id", doc.getId());
                    hotDoc.put("title", doc.getTitle());
                    hotDoc.put("viewCount", doc.getViewCount() != null ? doc.getViewCount() : 0);
                    result.add(hotDoc);
                }
            }
        } catch (Exception e) {
            log.warn("热门文档统计失败: {}", e.getMessage());
        }
        return result;
    }
    
    @Override
    public Map<String, Object> getDailyUploadStatistics() {
        Map<String, Object> result = new HashMap<>();
        try {
            QueryWrapper<Document> query = new QueryWrapper<>();
            query.select(
                    "DATE(create_time) as upload_date",
                    "COUNT(*) as upload_count"
            );
            query.ge("create_time", LocalDate.now().minusDays(6).atStartOfDay());
            query.groupBy("DATE(create_time)");
            query.orderByAsc("DATE(create_time)");

            List<Map<String, Object>> dbResults = documentMapper.selectMaps(query);

            List<Map<String, Object>> dailyStats = new ArrayList<>();
            Map<String, Long> dateCountMap = new HashMap<>();

            for (Map<String, Object> row : dbResults) {
                Object dateObj = row.get("upload_date");
                Object countObj = row.get("upload_count");
                if (dateObj != null && countObj != null) {
                    String raw = dateObj.toString();
                    String dateStr = raw.length() >= 10 ? raw.substring(0, 10) : raw;
                    dateCountMap.put(dateStr, toLong(countObj));
                }
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
            for (int i = 6; i >= 0; i--) {
                LocalDate date = LocalDate.now().minusDays(i);
                String dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
                String displayDate = date.format(formatter);

                Map<String, Object> dayStat = new HashMap<>();
                dayStat.put("date", displayDate);
                dayStat.put("count", dateCountMap.getOrDefault(dateStr, 0L));
                dailyStats.add(dayStat);
            }

            result.put("dailyStats", dailyStats);
        } catch (Exception e) {
            log.warn("每日上传统计查询失败: {}", e.getMessage());
            result.put("dailyStats", buildEmptyDailyStats());
        }
        return result;
    }

    private List<Map<String, Object>> buildEmptyDailyStats() {
        List<Map<String, Object>> dailyStats = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            Map<String, Object> dayStat = new HashMap<>();
            dayStat.put("date", date.format(formatter));
            dayStat.put("count", 0L);
            dailyStats.add(dayStat);
        }
        return dailyStats;
    }
}
