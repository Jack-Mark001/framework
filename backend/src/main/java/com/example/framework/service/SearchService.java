package com.example.framework.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.framework.entity.Document;

import java.util.List;
import java.util.Map;

/**
 * 搜索服务接口
 */
public interface SearchService {
    
    /**
     * 全文搜索文档
     * @param keyword 搜索关键词
     * @param category 分类过滤
     * @param current 当前页
     * @param size 每页大小
     * @return 搜索结果
     */
    Page<Document> searchDocuments(String keyword, String category, Integer current, Integer size);
    
    /**
     * 获取搜索建议
     * @param keyword 关键词前缀
     * @return 建议列表
     */
    List<String> getSuggestions(String keyword);
    
    /**
     * 重建搜索索引
     */
    void rebuildIndex();
}
