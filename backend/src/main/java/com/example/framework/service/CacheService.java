package com.example.framework.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简单的内存缓存服务（生产环境建议使用Redis）
 */
@Service
public class CacheService {
    
    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();
    
    /**
     * 获取缓存
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        CacheEntry entry = cache.get(key);
        if (entry == null) {
            return null;
        }
        
        // 检查是否过期
        if (entry.isExpired()) {
            cache.remove(key);
            return null;
        }
        
        return (T) entry.getValue();
    }
    
    /**
     * 设置缓存（默认5分钟过期）
     */
    public void put(String key, Object value) {
        put(key, value, 5 * 60 * 1000); // 5分钟
    }
    
    /**
     * 设置缓存（自定义过期时间）
     */
    public void put(String key, Object value, long ttlMillis) {
        cache.put(key, new CacheEntry(value, ttlMillis));
    }
    
    /**
     * 删除缓存
     */
    public void remove(String key) {
        cache.remove(key);
    }
    
    /**
     * 清空所有缓存
     */
    public void clear() {
        cache.clear();
    }
    
    /**
     * 缓存条目
     */
    private static class CacheEntry {
        private final Object value;
        private final long expireTime;
        
        public CacheEntry(Object value, long ttlMillis) {
            this.value = value;
            this.expireTime = System.currentTimeMillis() + ttlMillis;
        }
        
        public Object getValue() {
            return value;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
    }
}
