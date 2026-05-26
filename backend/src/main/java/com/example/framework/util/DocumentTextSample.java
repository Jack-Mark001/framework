package com.example.framework.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * 从上传文件中截取少量文本供 AI 分析（避免对大文件整体读入内存）。
 */
public final class DocumentTextSample {

    private DocumentTextSample() {
    }

    /**
     * 对 txt/md/csv/json 读取 UTF-8 文本片段；其它类型返回空串（由模型结合文件名推断）。
     */
    public static String readSample(MultipartFile file, int maxChars) {
        if (file == null || file.isEmpty()) {
            return "";
        }
        String name = file.getOriginalFilename();
        if (name == null) {
            return "";
        }
        String lower = name.toLowerCase();
        if (!(lower.endsWith(".txt") || lower.endsWith(".md") || lower.endsWith(".csv")
                || lower.endsWith(".json") || lower.endsWith(".log") || lower.endsWith(".xml"))) {
            return "";
        }
        try (InputStream in = file.getInputStream();
             InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            StringBuilder sb = new StringBuilder(Math.min(maxChars + 16, 16384));
            char[] buf = new char[8192];
            while (sb.length() < maxChars) {
                int need = maxChars - sb.length();
                int n = reader.read(buf, 0, Math.min(buf.length, need));
                if (n < 0) {
                    break;
                }
                sb.append(buf, 0, n);
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
