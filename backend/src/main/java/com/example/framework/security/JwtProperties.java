package com.example.framework.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 配置（application.yml 中 jwt.*）
 */
@Data
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /**
     * HS256 签名密钥原文（内部会做 SHA-256 派生为 256-bit）
     */
    private String secret = "change-me";

    /**
     * Token 有效期（毫秒），默认 24h
     */
    private long expirationMs = 86_400_000L;
}
