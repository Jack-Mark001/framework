package com.example.framework.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.framework.common.Result;
import com.example.framework.entity.User;
import com.example.framework.security.JwtService;
import com.example.framework.security.SecurityUtils;
import com.example.framework.service.OperationLogService;
import com.example.framework.service.UserService;
import com.example.framework.util.HttpRequestIp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import org.springframework.util.DigestUtils;

import jakarta.servlet.http.HttpServletRequest;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器
 */
@Tag(name = "用户管理", description = "用户登录、注册、查询等操作")
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private OperationLogService operationLogService;

    private static String trunc(String s, int max) {
        if (s == null) {
            return null;
        }
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }

    private void logAuth(HttpServletRequest request, Long userId, String userName, String operationType,
                         String description, int status, String errorMessage) {
        String ip = HttpRequestIp.resolve(request);
        String ua = trunc(request.getHeader("User-Agent"), 500);
        operationLogService.logOperationWithDetails(
                userId,
                userName != null ? userName : "anonymous",
                operationType,
                "AUTH",
                null,
                null,
                description,
                request.getMethod(),
                trunc(request.getRequestURI(), 500),
                ip,
                ua,
                null,
                status,
                errorMessage,
                null
        );
    }

    @Operation(summary = "用户登录", description = "用户使用用户名和密码登录系统")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody User loginUser, HttpServletRequest request) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", loginUser.getUsername());
        // 对输入的密码进行MD5加密后比较
        String encryptedPassword = DigestUtils.md5DigestAsHex(loginUser.getPassword().getBytes(StandardCharsets.UTF_8));
        queryWrapper.eq("password", encryptedPassword);
        queryWrapper.eq("deleted", 0);

        User user = userService.getOne(queryWrapper);

        if (user == null) {
            logAuth(request, null, loginUser.getUsername(), "LOGIN_FAIL",
                    "登录失败：用户名或密码错误", 0, "用户名或密码错误");
            return Result.error(401, "用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            logAuth(request, user.getId(), user.getUsername(), "LOGIN_FAIL",
                    "登录失败：账号已禁用", 0, "账号已被禁用");
            return Result.error(403, "账号已被禁用");
        }

        Map<String, Object> data = new HashMap<>();
        String jwt = jwtService.generateToken(user.getId(), user.getUsername(), user.getRole());
        data.put("token", jwt);
        // 不返回密码字段
        user.setPassword(null);
        data.put("userInfo", user);

        logAuth(request, user.getId(), user.getUsername(), "LOGIN_SUCCESS", "用户登录成功", 1, null);

        return Result.success(data);
    }

    @GetMapping("/list")
    public Result<List<User>> list() {
        if (!SecurityUtils.isAdmin()) {
            return Result.error(403, "需要管理员权限");
        }
        List<User> users = userService.list();
        return Result.success(users);
    }

    @GetMapping("/page")
    public Result<Page<User>> page(@RequestParam(defaultValue = "1") Integer current,
                                    @RequestParam(defaultValue = "10") Integer size,
                                    @RequestParam(value = "username", required = false) String username,
                                    @RequestParam(value = "status", required = false) Integer status) {
        if (!SecurityUtils.isAdmin()) {
            return Result.error(403, "需要管理员权限");
        }
        Page<User> page = new Page<>(current, size);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        
        // 添加搜索条件
        if (username != null && !username.isEmpty()) {
            queryWrapper.like("username", username);
        }
        
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        // 只查询未删除的用户
        queryWrapper.eq("deleted", 0);
        
        // admin 排最前，其余按注册时间从早到晚
        queryWrapper.orderBy(true, false, "role='admin'");
        queryWrapper.orderByAsc("create_time");
        
        Page<User> userPage = userService.page(page, queryWrapper);
        return Result.success(userPage);
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        Long uid = SecurityUtils.requireUserId();
        if (!uid.equals(id) && !SecurityUtils.isAdmin()) {
            return Result.error(403, "无权查看该用户信息");
        }
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    @PostMapping("/register")
    public Result<Boolean> register(@RequestBody User user, HttpServletRequest request) {
        try {
            System.out.println("========== 开始注册 ==========");
            System.out.println("用户名: " + user.getUsername());
            System.out.println("邮箱: " + user.getEmail());
            System.out.println("手机号: " + user.getPhone());
            
            // 检查用户名是否已存在
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("username", user.getUsername());
            User existUser = userService.getOne(queryWrapper);
            
            if (existUser != null) {
                logAuth(request, null, user.getUsername(), "REGISTER_FAIL",
                        "注册失败：用户名已存在", 0, "用户名已存在");
                return Result.error(400, "用户名已存在");
            }
            
            // 检查邮箱是否已存在
            if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                QueryWrapper<User> emailQueryWrapper = new QueryWrapper<>();
                emailQueryWrapper.eq("email", user.getEmail());
                User existEmailUser = userService.getOne(emailQueryWrapper);
                
                if (existEmailUser != null) {
                    logAuth(request, null, user.getUsername(), "REGISTER_FAIL",
                            "注册失败：邮箱已被注册", 0, "邮箱已被注册");
                    return Result.error(400, "邮箱已被注册");
                }
            }
            
            // 检查手机号是否已存在
            if (user.getPhone() != null && !user.getPhone().isEmpty()) {
                QueryWrapper<User> phoneQueryWrapper = new QueryWrapper<>();
                phoneQueryWrapper.eq("phone", user.getPhone());
                User existPhoneUser = userService.getOne(phoneQueryWrapper);
                
                if (existPhoneUser != null) {
                    logAuth(request, null, user.getUsername(), "REGISTER_FAIL",
                            "注册失败：手机号已被注册", 0, "手机号已被注册");
                    return Result.error(400, "手机号已被注册");
                }
            }
            
            // 对密码进行MD5加密
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                user.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes(StandardCharsets.UTF_8)));
            }
            
            // 设置默认值
            user.setStatus(1);
            user.setDeleted(0);
            user.setCreateTime(java.time.LocalDateTime.now());
            user.setUpdateTime(java.time.LocalDateTime.now());
            
            System.out.println("准备保存用户...");
            boolean result = userService.save(user);
            System.out.println("保存结果: " + result);
            System.out.println("========== 注册完成 ==========");
            if (result) {
                Long uid = user.getId();
                if (uid == null) {
                    User saved = userService.getOne(new QueryWrapper<User>().eq("username", user.getUsername()).eq("deleted", 0));
                    uid = saved != null ? saved.getId() : null;
                }
                logAuth(request, uid, user.getUsername(), "REGISTER_SUCCESS", "用户注册成功", 1, null);
            }
            return Result.success(result);
        } catch (Exception e) {
            System.err.println("========== 注册异常 ==========");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=============================");
            logAuth(request, null, user.getUsername(), "REGISTER_FAIL",
                    "注册异常", 0, trunc(e.getMessage(), 400));
            return Result.error(500, "注册失败: " + e.getClass().getSimpleName() + " - " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody User user) {
        if (!SecurityUtils.isAdmin()) {
            return Result.error(403, "需要管理员权限");
        }
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            return Result.error(400, "用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            return Result.error(400, "密码不能为空");
        }
        QueryWrapper<User> uw = new QueryWrapper<>();
        uw.eq("username", user.getUsername());
        uw.eq("deleted", 0);
        if (userService.count(uw) > 0) {
            return Result.error(400, "用户名已存在");
        }
        user.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes(StandardCharsets.UTF_8)));
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("user");
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        user.setDeleted(0);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        boolean result = userService.save(user);
        return Result.success(result);
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody User user) {
        if (!SecurityUtils.isAdmin()) {
            return Result.error(403, "需要管理员权限");
        }
        if (user.getId() == null) {
            return Result.error(400, "用户ID不能为空");
        }
        User existing = userService.getById(user.getId());
        if (existing == null || (existing.getDeleted() != null && existing.getDeleted() == 1)) {
            return Result.error(404, "用户不存在");
        }
        if (user.getUsername() != null && !user.getUsername().isBlank()
                && !user.getUsername().equals(existing.getUsername())) {
            QueryWrapper<User> uw = new QueryWrapper<>();
            uw.eq("username", user.getUsername());
            uw.eq("deleted", 0);
            if (userService.count(uw) > 0) {
                return Result.error(400, "用户名已存在");
            }
            existing.setUsername(user.getUsername());
        }
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            existing.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes(StandardCharsets.UTF_8)));
        }
        if (user.getEmail() != null) {
            existing.setEmail(user.getEmail());
        }
        if (user.getPhone() != null) {
            existing.setPhone(user.getPhone());
        }
        if (user.getRole() != null && !user.getRole().isBlank()) {
            existing.setRole(user.getRole());
        }
        if (user.getStatus() != null) {
            existing.setStatus(user.getStatus());
        }
        existing.setUpdateTime(LocalDateTime.now());
        boolean result = userService.updateById(existing);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        if (!SecurityUtils.isAdmin()) {
            return Result.error(403, "需要管理员权限");
        }
        boolean result = userService.removeById(id);
        return Result.success(result);
    }
}
