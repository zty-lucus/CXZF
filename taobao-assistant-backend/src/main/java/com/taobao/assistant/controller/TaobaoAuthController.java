package com.taobao.assistant.controller;

import com.taobao.assistant.common.result.Result;
import com.taobao.assistant.entity.TaobaoAuth;
import com.taobao.assistant.interceptor.JwtAuthInterceptor;
import com.taobao.assistant.service.taobao.TaobaoAuthService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class TaobaoAuthController {

    private final TaobaoAuthService taobaoAuthService;

    // ========== 淘宝授权 ==========

    @GetMapping("/api/v1/taobao/auth/url")
    public Result<Map<String, String>> getTaobaoAuthUrl() {
        Map<String, String> result = new HashMap<>();
        result.put("authUrl", taobaoAuthService.getAuthUrl("taobao"));
        return Result.success(result);
    }

    @GetMapping("/api/v1/taobao/auth/callback")
    public Result<Map<String, Object>> taobaoCallback(HttpServletRequest request,
                                                        @RequestParam String code) {
        Long userId = getUserIdFromRequest(request);
        if (userId == null) {
            return Result.error(401, "无法识别用户，请重新登录后授权");
        }
        TaobaoAuth auth = taobaoAuthService.handleCallback(userId, code, "taobao");
        Map<String, Object> data = new HashMap<>();
        data.put("nick", auth.getTaobaoNick());
        data.put("expire", auth.getTokenExpire());
        return Result.success(data);
    }

    // ========== 天猫授权 ==========

    @GetMapping("/api/v1/tmall/auth/url")
    public Result<Map<String, String>> getTmallAuthUrl() {
        Map<String, String> result = new HashMap<>();
        result.put("authUrl", taobaoAuthService.getAuthUrl("tmall"));
        return Result.success(result);
    }

    @GetMapping("/api/v1/tmall/auth/callback")
    public Result<Map<String, Object>> tmallCallback(HttpServletRequest request,
                                                       @RequestParam String code) {
        Long userId = getUserIdFromRequest(request);
        if (userId == null) {
            return Result.error(401, "无法识别用户，请重新登录后授权");
        }
        TaobaoAuth auth = taobaoAuthService.handleCallback(userId, code, "tmall");
        Map<String, Object> data = new HashMap<>();
        data.put("nick", auth.getTaobaoNick());
        data.put("expire", auth.getTokenExpire());
        return Result.success(data);
    }

    // ========== 通用接口（带platform参数） ==========

    @GetMapping("/api/v1/auth/status")
    public Result<Map<String, Object>> status(HttpServletRequest request,
                                                @RequestParam(defaultValue = "taobao") String platform) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        TaobaoAuth auth = taobaoAuthService.getAuth(userId, platform);

        Map<String, Object> data = new HashMap<>();
        data.put("platform", platform);
        if (auth != null && auth.getStatus() == 1) {
            data.put("authorized", true);
            data.put("nick", auth.getTaobaoNick());
            data.put("expire", auth.getTokenExpire());
            data.put("tokenValid", auth.getTokenExpire().isAfter(java.time.LocalDateTime.now()));
        } else {
            data.put("authorized", false);
        }
        return Result.success(data);
    }

    @PostMapping("/api/v1/auth/refresh")
    public Result<Void> refresh(HttpServletRequest request,
                                 @RequestParam(defaultValue = "taobao") String platform) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        taobaoAuthService.refreshToken(userId, platform);
        return Result.success();
    }

    @DeleteMapping("/api/v1/auth")
    public Result<Void> revoke(HttpServletRequest request,
                                @RequestParam(defaultValue = "taobao") String platform) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        taobaoAuthService.revokeAuth(userId, platform);
        return Result.success();
    }

    private Long getUserIdFromRequest(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        if (userId != null) return userId;

        String state = request.getParameter("state");
        if (state != null && !state.isEmpty()) {
            try {
                return Long.parseLong(state);
            } catch (NumberFormatException ignored) {}
        }
        return null;
    }
}
