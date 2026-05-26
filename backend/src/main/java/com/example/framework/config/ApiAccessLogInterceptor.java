package com.example.framework.config;

import com.example.framework.security.JwtUserPrincipal;
import com.example.framework.security.SecurityUtils;
import com.example.framework.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.framework.util.HttpRequestIp;

/**
 * 记录所有 /api/** 接口访问（异步写入 operation_log），供管理员审计与排障。
 * 登录、注册、匿名重置密码在 {@link com.example.framework.controller.UserController} 等处单独记 AUTH 类日志，此处排除以免重复。
 */
@Component
@RequiredArgsConstructor
public class ApiAccessLogInterceptor implements HandlerInterceptor {

    public static final String ATTR_START_MS = "apiAccessLogStartMs";

    private final OperationLogService operationLogService;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        if (handler instanceof HandlerMethod) {
            request.setAttribute(ATTR_START_MS, System.currentTimeMillis());
        }
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                @NonNull Object handler, Exception ex) {
        if (!(handler instanceof HandlerMethod hm)) {
            return;
        }
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return;
        }
        String uri = request.getRequestURI();
        if (uri == null || !uri.startsWith("/api/")) {
            return;
        }
        if (shouldSkip(uri)) {
            return;
        }

        Long start = (Long) request.getAttribute(ATTR_START_MS);
        Integer cost = null;
        if (start != null) {
            cost = (int) Math.min(Integer.MAX_VALUE, System.currentTimeMillis() - start);
        }

        Long userId = null;
        String userName = "anonymous";
        var opt = SecurityUtils.currentUser();
        if (opt.isPresent()) {
            JwtUserPrincipal p = opt.get();
            userId = p.getUserId();
            userName = p.getUsername() != null ? p.getUsername() : String.valueOf(userId);
        }

        String method = request.getMethod();
        String module = inferModule(uri);
        String opType = "API_" + method;
        String desc = truncate(method + " " + uri + querySuffix(request), 500);
        String ua = truncate(request.getHeader("User-Agent"), 500);
        String ip = HttpRequestIp.resolve(request);
        int status = ex != null ? 0 : 1;
        String err = ex != null ? truncate(ex.getMessage(), 500) : null;

        String bean = hm.getBeanType().getSimpleName();
        String mName = hm.getMethod().getName();
        String extra = "{\"handler\":\"" + bean + "#" + mName + "\"}";

        operationLogService.logOperationWithDetails(
                userId,
                userName,
                opType,
                module,
                null,
                null,
                desc,
                method,
                truncate(uri + querySuffix(request), 500),
                ip,
                ua,
                cost,
                status,
                err,
                extra
        );
    }

    private static boolean shouldSkip(String uri) {
        return uri.equals("/api/user/login")
                || uri.equals("/api/user/register")
                || uri.equals("/api/profile/reset-password");
    }

    private static String querySuffix(HttpServletRequest request) {
        String q = request.getQueryString();
        if (q == null || q.isEmpty()) {
            return "";
        }
        return "?" + truncate(q, 200);
    }

    private static String inferModule(String uri) {
        // /api/document/xxx -> DOCUMENT
        String[] parts = uri.split("/");
        if (parts.length > 2) {
            return parts[2].toUpperCase();
        }
        return "API";
    }

    private static String truncate(String s, int max) {
        if (s == null) {
            return null;
        }
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }
}
