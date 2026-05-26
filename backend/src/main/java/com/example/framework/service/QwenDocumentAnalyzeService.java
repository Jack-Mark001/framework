package com.example.framework.service;

import com.example.framework.dto.DocumentAiAnalyzeResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * 调用 DeepSeek API 分析文档元信息。
 * API Key：环境变量 DEEPSEEK / deepseek / DASHSCOPE_API_KEY（任选其一），或配置 dashscope.api-key；
 * 须保证启动 Spring Boot 的进程能读取到（IDE 运行需在 Run Configuration 里配置环境变量）。
 */
@Service
public class QwenDocumentAnalyzeService {

    private static final Logger log = LoggerFactory.getLogger(QwenDocumentAnalyzeService.class);
    private static final String COMPAT_URL = "https://api.deepseek.com/v1/chat/completions";

    private final ObjectMapper objectMapper;

    @Value("${dashscope.api-key:}")
    private String apiKey;

    @Value("${dashscope.model:deepseek-chat}")
    private String model;

    public QwenDocumentAnalyzeService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 启动时检查密钥是否注入（不打印密钥内容）。若仍为未配置，请完全退出并重启 IDE / 终端后再启动后端。
     */
    @PostConstruct
    public void logKeyConfigured() {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("DeepSeek API key 未加载：请确认 Windows 用户变量 deepseek/DEEPSEEK 已保存，并已重启 Cursor/IDE 与后端进程");
        } else {
            log.info("DeepSeek API key 已从环境/配置加载（长度 {}，模型 {}）", apiKey.trim().length(), model);
        }
    }

    public DocumentAiAnalyzeResult analyze(String fileName, String mimeType, String textSample) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "未配置 DeepSeek API Key：请在启动后端的进程环境中设置 DEEPSEEK、deepseek 或 DASHSCOPE_API_KEY（"
                            + "勿只在浏览器或前端终端设置），或在 application.yml / application-local.yml 中配置 dashscope.api-key");
        }

        String userPayload = buildUserPrompt(fileName, mimeType, textSample);
        ObjectNode reqRoot = objectMapper.createObjectNode();
        reqRoot.put("model", model);
        reqRoot.put("temperature", 0.2);
        ArrayNode messages = reqRoot.putArray("messages");
        ObjectNode sysMsg = messages.addObject();
        sysMsg.put("role", "system");
        sysMsg.put("content",
                "你只输出一个合法 JSON 对象，不要 Markdown 代码块，不要任何解释文字。"
                        + "字段：title（字符串）, category（必须是 tech、product、meeting、other 之一）,"
                        + "tags（字符串数组，3-6 个简短中文标签）, summary（2-4 句中文摘要）,"
                        + "keywords（字符串数组，5-10 个关键词）, analysis（一段中文，说明文档用途与要点）。");
        ObjectNode userMsg = messages.addObject();
        userMsg.put("role", "user");
        userMsg.put("content", userPayload);
        String body;
        try {
            body = objectMapper.writeValueAsString(reqRoot);
        } catch (Exception e) {
            throw new IllegalStateException("构造请求失败", e);
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(COMPAT_URL))
                .timeout(Duration.ofSeconds(120))
                .header("Authorization", "Bearer " + apiKey.trim())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("DeepSeek HTTP {} body: {}", response.statusCode(), response.body());
                throw new IllegalStateException("DeepSeek 接口错误 HTTP " + response.statusCode());
            }
            return parseFromChatResponse(response.body());
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用 DeepSeek 失败", e);
            throw new IllegalStateException("调用 AI 失败: " + e.getMessage(), e);
        }
    }

    private static String buildUserPrompt(String fileName, String mimeType, String textSample) {
        String sample = textSample == null ? "" : textSample;
        if (sample.length() > 12000) {
            sample = sample.substring(0, 12000) + "\n…（已截断）";
        }
        return "文件名：" + (fileName != null ? fileName : "") + "\n"
                + "MIME：" + (mimeType != null ? mimeType : "") + "\n"
                + "正文摘录（若为空则主要依据文件名推断，摘要与分析允许偏保守）：\n---\n"
                + sample + "\n---";
    }

    private DocumentAiAnalyzeResult parseFromChatResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode choices = root.path("choices");
        if (!choices.isArray() || choices.isEmpty()) {
            throw new IllegalStateException("AI 返回格式异常：无 choices");
        }
        String content = choices.get(0).path("message").path("content").asText("");
        content = stripMarkdownFence(content);
        JsonNode obj = tryParseJsonObject(content);
        return mapJsonToResult(obj);
    }

    private static String stripMarkdownFence(String content) {
        if (content == null) {
            return "";
        }
        String s = content.trim();
        if (s.startsWith("```")) {
            int firstNl = s.indexOf('\n');
            if (firstNl > 0) {
                s = s.substring(firstNl + 1);
            }
            int end = s.lastIndexOf("```");
            if (end >= 0) {
                s = s.substring(0, end).trim();
            }
        }
        return s.trim();
    }

    private JsonNode tryParseJsonObject(String content) throws Exception {
        try {
            return objectMapper.readTree(content);
        } catch (Exception e) {
            int i = content.indexOf('{');
            int j = content.lastIndexOf('}');
            if (i >= 0 && j > i) {
                return objectMapper.readTree(content.substring(i, j + 1));
            }
            throw e;
        }
    }

    private DocumentAiAnalyzeResult mapJsonToResult(JsonNode node) {
        DocumentAiAnalyzeResult r = new DocumentAiAnalyzeResult();
        r.setTitle(node.path("title").asText("").trim());
        String cat = node.path("category").asText("other").trim().toLowerCase();
        if (!List.of("tech", "product", "meeting", "other").contains(cat)) {
            cat = "other";
        }
        r.setCategory(cat);
        r.setSummary(node.path("summary").asText("").trim());
        r.setAnalysis(node.path("analysis").asText("").trim());
        r.setTags(readStringList(node.path("tags")));
        r.setKeywords(readStringList(node.path("keywords")));
        if (r.getTitle().isEmpty()) {
            r.setTitle("未命名文档");
        }
        return r;
    }

    private static List<String> readStringList(JsonNode arr) {
        List<String> out = new ArrayList<>();
        if (arr.isArray()) {
            for (JsonNode n : arr) {
                String s = n.asText("").trim();
                if (!s.isEmpty()) {
                    out.add(s);
                }
            }
        } else if (arr.isTextual()) {
            String s = arr.asText("");
            for (String part : s.split("[,，、;；]")) {
                String t = part.trim();
                if (!t.isEmpty()) {
                    out.add(t);
                }
            }
        }
        return out;
    }
}
