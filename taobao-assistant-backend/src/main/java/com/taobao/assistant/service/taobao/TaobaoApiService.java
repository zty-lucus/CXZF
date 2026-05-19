package com.taobao.assistant.service.taobao;

import com.fasterxml.jackson.databind.JsonNode;

public interface TaobaoApiService {

    /**
     * 调用淘宝API
     * @param method API方法名，如 taobao.item.add
     * @param accessToken 用户授权Token
     * @param bizParams 业务参数
     * @return JSON响应
     */
    JsonNode callApi(String method, String accessToken, java.util.Map<String, String> bizParams);

    /**
     * 调用淘宝/天猫API
     * @param method API方法名
     * @param accessToken 用户授权Token
     * @param bizParams 业务参数
     * @param platform 平台(taobao/tmall)
     * @return JSON响应
     */
    JsonNode callApi(String method, String accessToken, java.util.Map<String, String> bizParams, String platform);
}
