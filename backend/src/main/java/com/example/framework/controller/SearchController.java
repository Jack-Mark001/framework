package com.example.framework.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.framework.common.Result;
import com.example.framework.entity.Document;
import com.example.framework.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 搜索控制器
 */
@Tag(name = "搜索管理", description = "文档全文搜索相关接口")
@RestController
@RequestMapping("/api/search")
public class SearchController {
    
    @Autowired
    private SearchService searchService;
    
    /**
     * 全文搜索文档
     */
    @Operation(summary = "全文搜索", description = "根据关键词搜索文档标题、描述和文件名")
    @GetMapping("/documents")
    public Result<Page<Document>> searchDocuments(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "文档分类") @RequestParam(required = false) String category,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size) {
        
        Page<Document> result = searchService.searchDocuments(keyword, category, current, size);
        return Result.success(result);
    }
    
    /**
     * 获取搜索建议
     */
    @Operation(summary = "搜索建议", description = "根据输入前缀获取搜索建议")
    @GetMapping("/suggestions")
    public Result<List<String>> getSuggestions(
            @Parameter(description = "关键词前缀") @RequestParam String keyword) {
        
        List<String> suggestions = searchService.getSuggestions(keyword);
        return Result.success(suggestions);
    }
    
    /**
     * 重建搜索索引
     */
    @Operation(summary = "重建索引", description = "重新构建搜索索引（管理员操作）")
    @PostMapping("/rebuild-index")
    public Result<Boolean> rebuildIndex() {
        searchService.rebuildIndex();
        return Result.success(true);
    }
}
