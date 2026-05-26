package com.example.framework.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 通义千问文档智能分析结果（供前端展示与上传表单填充）
 */
@Data
public class DocumentAiAnalyzeResult {
    private String title = "";
    /** tech | product | meeting | other */
    private String category = "other";
    private List<String> tags = new ArrayList<>();
    private String summary = "";
    private List<String> keywords = new ArrayList<>();
    /** 模型对文档用途与要点的说明 */
    private String analysis = "";
}
