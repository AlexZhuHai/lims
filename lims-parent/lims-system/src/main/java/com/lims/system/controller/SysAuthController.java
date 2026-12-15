package com.lims.system.controller;

import com.lims.common.annotation.AuditLog;
import com.lims.common.dto.ApiResponse;
import com.lims.common.util.JwtUtils;
import com.lims.common.util.RedisUtils;
import com.lims.domain.entity.User;
import com.lims.system.service.SysMenuService;
import com.lims.system.service.SysUserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class SysAuthController {

    private final SysUserService sysUserService;
    private final SysMenuService sysMenuService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RedisUtils redisUtils;

    @GetMapping("/login")
    public ApiResponse<String> loginGet() {
        return ApiResponse.success("LIMS Login API");
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody LoginRequest request) {
        User user = sysUserService.getByUsername(request.getUsername());
        if (user == null || user.getStatus() == 0) {
            throw new BadCredentialsException("用户名或密码错误");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("用户名或密码错误");
        }

        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        user.setPassword(null);

        // Get user menus and permissions
        List<?> menus = sysMenuService.getUserMenus(user.getId());
        List<String> permissions = sysMenuService.getUserPermissions(user.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        result.put("menus", menus);
        result.put("permissions", permissions);

        return ApiResponse.success(result);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            // Blacklist the token (Redis may be unavailable in dev)
            try {
                redisUtils.set("jwt:blacklist:" + token, "1",
                        jwtUtils.parseToken(token).getExpiration().getTime() - System.currentTimeMillis(),
                        TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                // Redis unavailable — token can't be blacklisted, but logout still succeeds
            }
        }
        return ApiResponse.success();
    }

    @GetMapping("/userinfo")
    public ApiResponse<Map<String, Object>> userInfo(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        Long userId = jwtUtils.getUserId(token);
        User user = sysUserService.getById(userId);
        List<?> menus = sysMenuService.getUserMenus(userId);
        List<String> permissions = sysMenuService.getUserPermissions(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("menus", menus);
        result.put("permissions", permissions);
        return ApiResponse.success(result);
    }

    @GetMapping("/menus")
    public ApiResponse<List<?>> getCurrentUserMenus(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        Long userId = jwtUtils.getUserId(token);
        return ApiResponse.success(sysMenuService.getUserMenus(userId));
    }

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
}