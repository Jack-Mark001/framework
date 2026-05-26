package com.example.framework.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 从请求中解析客户端 IP（支持反向代理 X-Forwarded-For）
 */
public final class HttpRequestIp {

    private HttpRequestIp() {
    }

    public static String resolve(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            int comma = xff.indexOf(',');
            return (comma > 0 ? xff.substring(0, comma) : xff).trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }
}
