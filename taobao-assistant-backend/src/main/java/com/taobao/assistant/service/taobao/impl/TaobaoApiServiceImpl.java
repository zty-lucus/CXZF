package com.taobao.assistant.service.taobao.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taobao.assistant.common.exception.BusinessException;
import com.taobao.assistant.common.result.ResultCode;
import com.taobao.assistant.service.taobao.TaobaoApiService;
import com.taobao.assistant.util.HttpClientUtil;
import com.taobao.assistant.util.TaobaoSignUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaobaoApiServiceImpl implements TaobaoApiService {

    @Value("${app.taobao.app-key}")
    private String appKey;

    @Value("${app.taobao.app-secret}")
    private String appSecret;

    @Value("${app.tmall.app-key:}")
    private String tmallAppKey;

    @Value("${app.tmall.app-secret:}")
    private String tmallAppSecret;

    @Value("${app.taobao.api-url:https://eco.taobao.com/router/rest}")
    private String taobaoApiUrl;

    private final ObjectMapper objectMapper;

    @Override
    public JsonNode callApi(String method, String accessToken, Map<String, String> bizParams) {
        return callApi(method, accessToken, bizParams, "taobao");
    }

    public JsonNode callApi(String method, String accessToken, Map<String, String> bizParams, String platform) {
        // 根据平台选择appKey和appSecret
        String effectiveAppKey = "tmall".equals(platform) ? tmallAppKey : appKey;
        String effectiveAppSecret = "tmall".equals(platform) ? tmallAppSecret : appSecret;

        // 1. 构建公共参数
        Map<String, String> params = new HashMap<>();
        params.put("method", method);
        params.put("app_key", effectiveAppKey);
        params.put("format", "json");
        params.put("v", "2.0");
        params.put("sign_method", "hmac");
        params.put("timestamp", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        params.put("partner_id", "top-sdk-java");

        if (accessToken != null) {
            params.put("session", accessToken);
        }

        // 2. 合并业务参数
        if (bizParams != null) {
            params.putAll(bizParams);
        }

        // 3. 签名
        String sign = TaobaoSignUtil.sign(params, effectiveAppSecret);
        params.put("sign", sign);

        // 4. 发送请求
        String response = HttpClientUtil.post(taobaoApiUrl, params);
        log.debug("淘宝API响应 [{}]: {}", method, response);

        // 5. 解析响应
        try {
            JsonNode root = objectMapper.readTree(response);

            // 检查错误响应
            if (root.has("error_response")) {
                JsonNode error = root.get("error_response");
                int code = error.has("code") ? error.get("code").asInt() : -1;
                String msg = error.has("sub_msg") ? error.get("sub_msg").asText() :
                        error.has("msg") ? error.get("msg").asText() : "未知错误";
                log.error("淘宝API错误 [{}]: code={}, msg={}", method, code, msg);
                throw new BusinessException(ResultCode.TAOBAO_API_ERROR.getCode(), "淘宝API错误: " + msg);
            }

            return root;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("淘宝API响应解析失败: {}", response, e);
            throw new BusinessException(ResultCode.TAOBAO_API_ERROR);
        }
    }
}
