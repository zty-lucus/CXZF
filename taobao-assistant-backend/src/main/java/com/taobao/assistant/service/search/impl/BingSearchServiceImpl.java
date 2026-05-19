package com.taobao.assistant.service.search.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taobao.assistant.service.search.WebSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class BingSearchServiceImpl implements WebSearchService {

    @Value("${app.search.bing-api-key:}")
    private String bingApiKey;

    @Value("${app.search.provider:bing}")
    private String provider;

    @Value("${app.search.bing-url:https://api.bing.microsoft.com/v7.0/search}")
    private String bingApiUrl;

    private final ObjectMapper objectMapper;

    private static final Map<String, String> PLATFORM_DOMAINS = Map.of(
            "taobao", "site:taobao.com",
            "tmall", "site:tmall.com",
            "jd", "site:jd.com",
            "pinduoduo", "site:pinduoduo.com"
    );

    private static final Map<String, String> PLATFORM_NAMES = Map.of(
            "taobao", "淘宝",
            "tmall", "天猫",
            "jd", "京东",
            "pinduoduo", "拼多多"
    );

    @Override
    public List<SearchResult> searchProducts(String keyword, String platform, int limit) {
        if (bingApiKey == null || bingApiKey.isEmpty()) {
            log.warn("Bing API Key未配置，返回空结果");
            return Collections.emptyList();
        }

        try {
            List<SearchResult> allResults = new ArrayList<>();

            if (platform != null && !platform.isEmpty()) {
                allResults = searchPlatform(keyword, platform, limit);
            } else {
                // 搜索所有平台
                for (String p : PLATFORM_DOMAINS.keySet()) {
                    List<SearchResult> results = searchPlatform(keyword, p, Math.max(limit / 4, 2));
                    allResults.addAll(results);
                }
            }

            return allResults.subList(0, Math.min(allResults.size(), limit));
        } catch (Exception e) {
            log.error("Bing搜索失败: keyword={}", keyword, e);
            return Collections.emptyList();
        }
    }

    private List<SearchResult> searchPlatform(String keyword, String platform, int limit) throws Exception {
        String siteQuery = PLATFORM_DOMAINS.getOrDefault(platform, "");
        String query = keyword + " " + siteQuery;
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);

        String url = bingApiUrl + "?q=" + encodedQuery + "&count=" + limit + "&mkt=zh-CN";

        Map<String, String> headers = new HashMap<>();
        headers.put("Ocp-Apim-Subscription-Key", bingApiKey);

        String response = httpGet(url, headers);
        return parseResults(response, platform);
    }

    private List<SearchResult> parseResults(String response, String platform) {
        List<SearchResult> results = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode webPages = root.path("webPages").path("value");

            if (webPages.isArray()) {
                for (JsonNode page : webPages) {
                    SearchResult result = new SearchResult();
                    result.setTitle(page.path("name").asText(""));
                    result.setUrl(page.path("url").asText(""));
                    result.setSnippet(page.path("snippet").asText(""));
                    result.setPlatform(PLATFORM_NAMES.getOrDefault(platform, platform));

                    // 尝试获取缩略图
                    JsonNode thumbnail = page.path("thumbnailUrl");
                    if (!thumbnail.isMissingNode()) {
                        result.setThumbnailUrl(thumbnail.asText(""));
                    }

                    if (!result.getTitle().isEmpty() && !result.getUrl().isEmpty()) {
                        results.add(result);
                    }
                }
            }
        } catch (Exception e) {
            log.error("解析Bing搜索结果失败", e);
        }
        return results;
    }

    private String httpGet(String urlStr, Map<String, String> headers) throws Exception {
        java.net.URL url = java.net.URI.create(urlStr).toURL();
        java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);
        conn.setRequestProperty("User-Agent", "TaobaoAssistant/1.0");
        if (headers != null) {
            headers.forEach(conn::setRequestProperty);
        }

        try (var is = conn.getResponseCode() >= 400 ? conn.getErrorStream() : conn.getInputStream()) {
            return is != null ? new String(is.readAllBytes(), StandardCharsets.UTF_8) : "";
        }
    }
}
