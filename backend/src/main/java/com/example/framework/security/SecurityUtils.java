package com.example.framework.security;

import com.example.framework.exception.BusinessException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * 从 SecurityContext 读取当前 JWT 用户
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Optional<JwtUserPrincipal> currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        if (auth.getPrincipal() instanceof JwtUserPrincipal p) {
            return Optional.of(p);
        }
        return Optional.empty();
    }

    public static Optional<Long> currentUserId() {
        return currentUser().map(JwtUserPrincipal::getUserId);
    }

    public static Long requireUserId() {
        return currentUserId().orElseThrow(() -> new BusinessException(401, "未登录或令牌无效"));
    }

    public static boolean isAdmin() {
        return currentUser().map(u -> "admin".equalsIgnoreCase(u.getRole())).orElse(false);
    }
}
