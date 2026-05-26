package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.framework.entity.Document;
import com.example.framework.entity.DocumentContent;
import com.example.framework.mapper.DocumentContentMapper;
import com.example.framework.mapper.DocumentMapper;
import com.example.framework.service.SearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 搜索服务实现类（基于数据库的全文搜索）
 */
@Slf4j
@Service
public class SearchServiceImpl implements SearchService {
    
    @Autowired
    private DocumentMapper documentMapper;
    
    @Autowired
    private DocumentContentMapper documentContentMapper;
    
    @Override
    public Page<Document> searchDocuments(String keyword, String category, Integer current, Integer size) {
        log.info("搜索文档: keyword={}, category={}, page={}", keyword, category, current);
        
        Page<Document> page = new Page<>(current, size);
        QueryWrapper<Document> queryWrapper = new QueryWrapper<>();
        
        // 构建搜索条件
        if (keyword != null && !keyword.trim().isEmpty()) {
            String searchKeyword = "%" + keyword.trim() + "%";
            queryWrapper.and(wrapper -> wrapper
                    .like("title", searchKeyword)
                    .or()
                    .like("description", searchKeyword)
                    .or()
                    .like("file_name", searchKeyword)
            );
        }
        
        // 分类过滤
        if (category != null && !category.trim().isEmpty()) {
            queryWrapper.eq("category", category);
        }
        
        // 只查询已通过的文档
        queryWrapper.eq("status", "approved");
        queryWrapper.eq("deleted", 0);
        
        // 按相关度排序（这里简化为按创建时间倒序）
        queryWrapper.orderByDesc("create_time");
        
        Page<Document> result = documentMapper.selectPage(page, queryWrapper);
        log.info("搜索结果: total={}", result.getTotal());
        
        return result;
    }
    
    @Override
    public List<String> getSuggestions(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        String searchKeyword = keyword.trim() + "%";
        QueryWrapper<Document> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("DISTINCT title");
        queryWrapper.like("title", searchKeyword);
        queryWrapper.eq("status", "approved");
        queryWrapper.eq("deleted", 0);
        queryWrapper.last("LIMIT 10");
        
        List<Document> documents = documentMapper.selectList(queryWrapper);
        return documents.stream()
                .map(Document::getTitle)
                .collect(Collectors.toList());
    }
    
    @Override
    public void rebuildIndex() {
        log.info("开始重建搜索索引");
        // 对于基于数据库的搜索，不需要显式重建索引
        // 如果使用Elasticsearch等搜索引擎，这里需要实现索引重建逻辑
        log.info("搜索索引重建完成");
    }
}
