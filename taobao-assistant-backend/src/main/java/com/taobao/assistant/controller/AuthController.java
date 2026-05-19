package com.taobao.assistant.controller;

import com.taobao.assistant.common.result.Result;
import com.taobao.assistant.dto.request.*;
import com.taobao.assistant.dto.response.UserProfileResponse;
import com.taobao.assistant.dto.vo.TokenVO;
import com.taobao.assistant.interceptor.JwtAuthInterceptor;
import com.taobao.assistant.service.UserService;
import com.taobao.assistant.service.storage.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "认证管理", description = "用户登录注册与个人中心")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final FileStorageService fileStorageService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<TokenVO> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        String ip = getClientIp(httpRequest);
        TokenVO tokenVO = userService.login(request, ip);
        return Result.success(tokenVO);
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        userService.register(request);
        return Result.success();
    }

    @Operation(summary = "获取个人信息")
    @GetMapping("/profile")
    public Result<UserProfileResponse> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        return Result.success(userService.getProfile(userId));
    }

    @Operation(summary = "更新个人信息")
    @PutMapping("/profile")
    public Result<Void> updateProfile(HttpServletRequest request, @Valid @RequestBody ProfileUpdateRequest profileRequest) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        userService.updateProfile(userId, profileRequest);
        return Result.success();
    }

    @Operation(summary = "上传头像")
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(HttpServletRequest request, @RequestParam("file") MultipartFile file) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        String avatarUrl = fileStorageService.store(file, "avatars");
        ProfileUpdateRequest profileRequest = new ProfileUpdateRequest();
        profileRequest.setAvatar(avatarUrl);
        userService.updateProfile(userId, profileRequest);
        return Result.success(avatarUrl);
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(HttpServletRequest request, @Valid @RequestBody PasswordChangeRequest passwordRequest) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        userService.changePassword(userId, passwordRequest);
        return Result.success();
    }

    @Operation(summary = "请求密码重置", description = "通过用户名和邮箱验证身份，生成重置码")
    @PostMapping("/reset-password/request")
    public Result<Void> requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        userService.requestPasswordReset(request);
        return Result.success();
    }

    @Operation(summary = "确认密码重置", description = "使用重置码设置新密码")
    @PostMapping("/reset-password/confirm")
    public Result<Void> confirmPasswordReset(@Valid @RequestBody PasswordResetConfirmRequest request) {
        userService.confirmPasswordReset(request);
        return Result.success();
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
