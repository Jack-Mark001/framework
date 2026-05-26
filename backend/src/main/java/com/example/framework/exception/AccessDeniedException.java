package com.example.framework.exception;

/**
 * 权限不足异常
 */
public class AccessDeniedException extends BusinessException {
    
    public AccessDeniedException(String message) {
        super(403, message);
    }
}
