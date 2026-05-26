package com.example.framework.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件存储服务
 */
@Component
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);
    
    @Value("${file.upload.path:./uploads}")
    private String uploadPath;
    
    // 允许的文件类型白名单
    private static final List<String> ALLOWED_TYPES = Arrays.asList(
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "application/vnd.ms-powerpoint",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "text/plain",
        "text/markdown",
        "image/jpeg",
        "image/png",
        "image/gif",
        "image/webp"
    );
    
    // 最大文件大小 50MB
    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024;

    /**
     * 部分浏览器将 .md / .txt 标为 application/octet-stream，按扩展名放行
     */
    private static boolean isAllowedUpload(MultipartFile file) {
        String contentType = file.getContentType();
        String lower = contentType != null ? contentType.toLowerCase() : "";
        if (ALLOWED_TYPES.contains(lower)) {
            return true;
        }
        if ("application/octet-stream".equals(lower) || contentType == null) {
            String name = file.getOriginalFilename();
            if (name == null) {
                return false;
            }
            String n = name.toLowerCase();
            return n.endsWith(".md") || n.endsWith(".markdown") || n.endsWith(".txt") || n.endsWith(".log");
        }
        return false;
    }
    
    /**
     * 存储文件
     * @param file 上传的文件
     * @return 文件存储路径
     */
    public String storeFile(MultipartFile file) throws IOException {
        // 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IOException("文件大小超过限制（最大50MB）");
        }
        
        if (!isAllowedUpload(file)) {
            throw new IOException("不支持的文件类型");
        }
        
        // 生成文件名（使用UUID避免重名）
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = UUID.randomUUID().toString() + extension;
        
        // 按日期组织目录结构
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String dirPath = uploadPath + "/" + datePath;
        
        // 创建目录
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        // 保存文件
        Path filePath = Paths.get(dirPath, newFilename);
        Files.copy(file.getInputStream(), filePath);
        
        // 返回相对路径
        return datePath + "/" + newFilename;
    }
    
    /**
     * 删除磁盘上的文件（相对路径为空则跳过；任意异常吞掉并记日志，避免影响数据库删除）
     * @param filePath 相对 uploads 根目录的路径，可为 null
     */
    public void deleteFile(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            log.debug("跳过删除文件：路径为空");
            return;
        }
        try {
            Path base = Paths.get(uploadPath).toAbsolutePath().normalize();
            Path target = base.resolve(filePath).normalize().toAbsolutePath();
            if (!target.startsWith(base)) {
                log.warn("拒绝删除路径越界文件: {}", filePath);
                return;
            }
            Files.deleteIfExists(target);
        } catch (Exception e) {
            log.warn("删除物理文件失败 path={}: {}", filePath, e.getMessage());
        }
    }
    
    /**
     * 获取文件完整路径
     * @param filePath 文件相对路径
     * @return 文件完整路径
     */
    public String getFullPath(String filePath) {
        return uploadPath + "/" + filePath;
    }

    /**
     * 将 UTF-8 文本覆盖写入已存在的上传附件（用于 .txt / .md 等与在线正文同步）
     */
    public void overwriteTextFile(String relativePath, String utf8Content) throws IOException {
        if (relativePath == null || relativePath.isBlank()) {
            throw new IOException("文件路径为空");
        }
        Path path = Paths.get(getFullPath(relativePath));
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        String body = utf8Content != null ? utf8Content : "";
        Files.writeString(path, body, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
    
    /**
     * 存储字节数组（用于头像等）
     * @param data 文件字节数据
     * @param fileName 文件名
     * @return 文件存储路径
     */
    public String storeFileBytes(byte[] data, String fileName) throws IOException {
        // 创建专门的头像目录
        String avatarDir = uploadPath + "/avatars";
        File dir = new File(avatarDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        Path targetLocation = Paths.get(avatarDir, fileName);
        Files.copy(new ByteArrayInputStream(data), targetLocation, 
                   StandardCopyOption.REPLACE_EXISTING);
        
        return "avatars/" + fileName;
    }
}
