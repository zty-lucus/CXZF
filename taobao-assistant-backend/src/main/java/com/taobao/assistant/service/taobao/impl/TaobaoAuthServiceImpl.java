package com.taobao.assistant.service.taobao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taobao.assistant.common.exception.BusinessException;
import com.taobao.assistant.common.result.ResultCode;
import com.taobao.assistant.entity.TaobaoAuth;
import com.taobao.assistant.mapper.TaobaoAuthMapper;
import com.taobao.assistant.service.taobao.TaobaoAuthService;
import com.taobao.assistant.util.HttpClientUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaobaoAuthServiceImpl implements TaobaoAuthService {

    @Value("${app.taobao.app-key}")
    private String appKey;

    @Value("${app.taobao.app-secret}")
    private String appSecret;

    @Value("${app.taobao.callback-url}")
    private String callbackUrl;

    @Value("${app.tmall.app-key:}")
    private String tmallAppKey;

    @Value("${app.tmall.app-secret:}")
    private String tmallAppSecret;

    @Value("${app.tmall.callback-url:}")
    private String tmallCallbackUrl;

    private final TaobaoAuthMapper taobaoAuthMapper;
    private final ObjectMapper objectMapper;

    @Value("${app.taobao.auth-url:https://oauth.taobao.com/authorize}")
    private String authUrl;

    @Value("${app.taobao.token-url:https://oauth.taobao.com/token}")
    private String tokenUrl;

    private static final String SCOPE = "item,picture,user";

    @Override
    public String getAuthUrl() {
        return getAuthUrl("taobao");
    }

    @Override
    public String getAuthUrl(String platform) {
        String key = "tmall".equals(platform) ? tmallAppKey : appKey;
        String callback = "tmall".equals(platform) ? tmallCallbackUrl : callbackUrl;
        return String.format("%s?response_type=code&client_id=%s&redirect_uri=%s&scope=%s&view=web",
                authUrl, key, callback, SCOPE);
    }

    @Override
    public TaobaoAuth handleCallback(Long userId, String code) {
        return handleCallback(userId, code, "taobao");
    }

    @Override
    public TaobaoAuth handleCallback(Long userId, String code, String platform) {
        try {
            String key = "tmall".equals(platform) ? tmallAppKey : appKey;
            String secret = "tmall".equals(platform) ? tmallAppSecret : appSecret;
            String callback = "tmall".equals(platform) ? tmallCallbackUrl : callbackUrl;

            Map<String, String> params = new HashMap<>();
            params.put("grant_type", "authorization_code");
            params.put("client_id", key);
            params.put("client_secret", secret);
            params.put("code", code);
            params.put("redirect_uri", callback);

            String response = HttpClientUtil.post(tokenUrl, params);
            JsonNode root = objectMapper.readTree(response);

            if (root.has("error")) {
                String error = root.has("error_description") ?
                        root.get("error_description").asText() : root.get("error").asText();
                throw new BusinessException(ResultCode.TAOBAO_API_ERROR.getCode(), "授权失败: " + error);
            }

            String accessToken = root.get("access_token").asText();
            String refreshToken = root.has("refresh_token") ? root.get("refresh_token").asText() : null;
            Long taobaoUserId = root.has("taobao_user_id") ? root.get("taobao_user_id").asLong() : null;
            String taobaoNick = root.has("taobao_user_nick") ? root.get("taobao_user_nick").asText() : null;
            int expiresIn = root.has("expires_in") ? root.get("expires_in").asInt() : 0;
            int refreshExpiresIn = root.has("r2_expires_in") ? root.get("r2_expires_in").asInt() : 0;

            TaobaoAuth auth = getAuth(userId, platform);
            if (auth == null) {
                auth = new TaobaoAuth();
                auth.setUserId(userId);
                auth.setPlatform(platform);
            }

            auth.setAppKey(key);
            auth.setAccessToken(accessToken);
            auth.setRefreshToken(refreshToken);
            auth.setTaobaoUserId(taobaoUserId);
            auth.setTaobaoNick(taobaoNick);
            auth.setTokenExpire(LocalDateTime.now().plusSeconds(expiresIn));
            auth.setRefreshExpire(LocalDateTime.now().plusSeconds(refreshExpiresIn));
            auth.setAuthScope(SCOPE);
            auth.setStatus(1);

            if (auth.getId() == null) {
                taobaoAuthMapper.insert(auth);
            } else {
                taobaoAuthMapper.updateById(auth);
            }

            return auth;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("授权回调处理失败: platform={}", platform, e);
            throw new BusinessException(ResultCode.TAOBAO_API_ERROR.getCode(), "授权处理失败: " + e.getMessage());
        }
    }

    @Override
    public TaobaoAuth getAuth(Long userId) {
        return getAuth(userId, "taobao");
    }

    @Override
    public TaobaoAuth getAuth(Long userId, String platform) {
        return taobaoAuthMapper.selectOne(
                new LambdaQueryWrapper<TaobaoAuth>()
                        .eq(TaobaoAuth::getUserId, userId)
                        .eq(TaobaoAuth::getPlatform, platform)
                        .eq(TaobaoAuth::getStatus, 1)
                        .last("LIMIT 1")
        );
    }

    @Override
    public TaobaoAuth refreshToken(Long userId) {
        return refreshToken(userId, "taobao");
    }

    @Override
    public TaobaoAuth refreshToken(Long userId, String platform) {
        TaobaoAuth auth = getAuth(userId, platform);
        if (auth == null || auth.getRefreshToken() == null) {
            throw new BusinessException(ResultCode.TAOBAO_AUTH_NOT_FOUND);
        }

        try {
            String key = "tmall".equals(platform) ? tmallAppKey : appKey;
            String secret = "tmall".equals(platform) ? tmallAppSecret : appSecret;

            Map<String, String> params = new HashMap<>();
            params.put("grant_type", "refresh_token");
            params.put("client_id", key);
            params.put("client_secret", secret);
            params.put("refresh_token", auth.getRefreshToken());

            String response = HttpClientUtil.post(tokenUrl, params);
            JsonNode root = objectMapper.readTree(response);

            if (root.has("error")) {
                auth.setStatus(0);
                taobaoAuthMapper.updateById(auth);
                throw new BusinessException(ResultCode.TAOBAO_AUTH_EXPIRED);
            }

            auth.setAccessToken(root.get("access_token").asText());
            if (root.has("refresh_token")) {
                auth.setRefreshToken(root.get("refresh_token").asText());
            }
            int expiresIn = root.has("expires_in") ? root.get("expires_in").asInt() : 0;
            int refreshExpiresIn = root.has("r2_expires_in") ? root.get("r2_expires_in").asInt() : 0;
            auth.setTokenExpire(LocalDateTime.now().plusSeconds(expiresIn));
            auth.setRefreshExpire(LocalDateTime.now().plusSeconds(refreshExpiresIn));
            auth.setStatus(1);

            taobaoAuthMapper.updateById(auth);
            return auth;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("刷新Token失败: platform={}", platform, e);
            throw new BusinessException(ResultCode.TAOBAO_API_ERROR.getCode(), "Token刷新失败");
        }
    }

    @Override
    public void revokeAuth(Long userId) {
        revokeAuth(userId, "taobao");
    }

    @Override
    public void revokeAuth(Long userId, String platform) {
        TaobaoAuth auth = getAuth(userId, platform);
        if (auth != null) {
            auth.setStatus(0);
            taobaoAuthMapper.updateById(auth);
        }
    }

    @Override
    public boolean isAuthorized(Long userId) {
        return isAuthorized(userId, "taobao");
    }

    @Override
    public boolean isAuthorized(Long userId, String platform) {
        TaobaoAuth auth = getAuth(userId, platform);
        return auth != null && auth.getStatus() == 1 && auth.getTokenExpire().isAfter(LocalDateTime.now());
    }
}
