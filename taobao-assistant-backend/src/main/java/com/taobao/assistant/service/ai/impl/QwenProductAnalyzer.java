package com.taobao.assistant.service.ai.impl;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taobao.assistant.common.exception.BusinessException;
import com.taobao.assistant.common.result.ResultCode;
import com.taobao.assistant.dto.response.SearchResultResponse;
import com.taobao.assistant.service.ai.AiProductAnalyzer;
import com.taobao.assistant.service.search.WebSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.ai.provider", havingValue = "dashscope")
public class QwenProductAnalyzer implements AiProductAnalyzer {

    @Value("${app.ai.api-key}")
    private String apiKey;

    @Value("${app.ai.model}")
    private String model;

    private final ObjectMapper objectMapper;
    private final WebSearchService webSearchService;

    @Override
    public List<SearchResultResponse> searchProducts(String keyword, String platform, int limit) {
        String systemPrompt = loadPromptTemplate("product-analyze.txt");

        // 先通过搜索引擎获取真实商品数据
        List<WebSearchService.SearchResult> searchResults = webSearchService.searchProducts(keyword, platform, limit);

        String searchContext;
        if (searchResults.isEmpty()) {
            searchContext = "未找到搜索结果，请基于你的知识生成商品数据。";
        } else {
            StringBuilder sb = new StringBuilder("以下是真实的电商平台搜索结果，请基于这些数据整理商品信息：\n\n");
            for (int i = 0; i < searchResults.size(); i++) {
                WebSearchService.SearchResult r = searchResults.get(i);
                sb.append(String.format("【%d】%s\n平台: %s\n链接: %s\n摘要: %s\n\n",
                        i + 1, r.getTitle(), r.getPlatform(), r.getUrl(), r.getSnippet()));
            }
            searchContext = sb.toString();
        }

        String userPrompt = String.format(
                "关键词: %s\n需要返回: %d条结果\n%s\n\n%s",
                keyword, limit,
                platform != null ? "指定平台: " + platform : "平台: 淘宝/天猫/京东/拼多多",
                searchContext
        );

        String response = callAiWithSearch(systemPrompt, userPrompt);
        return parseSearchResults(response);
    }

    @Override
    public SearchResultResponse analyzeUrl(String url) {
        String systemPrompt = loadPromptTemplate("url-analyze.txt");
        String userPrompt = "请分析以下商品链接，提取商品信息:\n" + url;

        String response = callAi(systemPrompt, userPrompt);
        List<SearchResultResponse> results = parseSearchResults(response);
        if (results.isEmpty()) {
            throw new BusinessException(ResultCode.AI_PARSE_ERROR);
        }
        return results.get(0);
    }

    @Override
    public String[] matchCategory(String title, String description) {
        String systemPrompt = loadPromptTemplate("category-match.txt");
        String userPrompt = String.format("商品标题: %s\n商品描述: %s", title, description);

        String response = callAi(systemPrompt, userPrompt);

        try {
            Map<String, Object> result = objectMapper.readValue(extractJson(response), new TypeReference<>() {});
            String catName = (String) result.getOrDefault("catName", "");
            String catId = String.valueOf(result.getOrDefault("catId", ""));
            return new String[]{catId, catName};
        } catch (Exception e) {
            log.warn("AI类目匹配解析失败: {}", response, e);
            return new String[]{"", ""};
        }
    }

    private String callAi(String systemPrompt, String userPrompt) {
        try {
            Generation gen = new Generation();

            List<Message> messages = new ArrayList<>();
            Message sysMsg = Message.builder()
                    .role(Role.SYSTEM.getValue())
                    .content(systemPrompt)
                    .build();
            Message userMsg = Message.builder()
                    .role(Role.USER.getValue())
                    .content(userPrompt)
                    .build();
            messages.add(sysMsg);
            messages.add(userMsg);

            GenerationParam param = GenerationParam.builder()
                    .apiKey(apiKey)
                    .model(model)
                    .messages(messages)
                    .resultFormat("message")
                    .build();

            GenerationResult result = gen.call(param);
            return result.getOutput().getChoices().get(0).getMessage().getContent();
        } catch (Exception e) {
            log.error("AI服务调用失败", e);
            throw new BusinessException(ResultCode.AI_SERVICE_ERROR);
        }
    }

    private String callAiWithSearch(String systemPrompt, String userPrompt) {
        try {
            Generation gen = new Generation();

            List<Message> messages = new ArrayList<>();
            Message sysMsg = Message.builder()
                    .role(Role.SYSTEM.getValue())
                    .content(systemPrompt)
                    .build();
            Message userMsg = Message.builder()
                    .role(Role.USER.getValue())
                    .content(userPrompt)
                    .build();
            messages.add(sysMsg);
            messages.add(userMsg);

            GenerationParam param = GenerationParam.builder()
                    .apiKey(apiKey)
                    .model(model)
                    .messages(messages)
                    .resultFormat("message")
                    .enableSearch(true)
                    .build();

            GenerationResult result = gen.call(param);
            return result.getOutput().getChoices().get(0).getMessage().getContent();
        } catch (Exception e) {
            log.error("AI联网搜索服务调用失败", e);
            throw new BusinessException(ResultCode.AI_SERVICE_ERROR);
        }
    }

    private List<SearchResultResponse> parseSearchResults(String aiResponse) {
        try {
            String json = extractJson(aiResponse);
            Map<String, Object> root = objectMapper.readValue(json, new TypeReference<>() {});

            Object productsObj = root.get("products");
            if (productsObj == null) {
                // 尝试直接解析为数组
                return objectMapper.readValue(json, new TypeReference<List<SearchResultResponse>>() {});
            }

            List<Map<String, Object>> products = objectMapper.convertValue(productsObj, new TypeReference<>() {});
            List<SearchResultResponse> results = new ArrayList<>();

            for (int i = 0; i < products.size(); i++) {
                Map<String, Object> p = products.get(i);
                SearchResultResponse resp = new SearchResultResponse();
                resp.setSearchId(UUID.randomUUID().toString().replace("-", ""));
                resp.setTitle(getString(p, "title"));
                resp.setSubTitle(getString(p, "subTitle"));
                resp.setPrice(getBigDecimal(p, "price"));
                resp.setOriginalPrice(getBigDecimal(p, "originalPrice"));
                resp.setDescription(getString(p, "description"));
                resp.setCategory(getString(p, "category"));
                resp.setSourcePlatform(getString(p, "sourcePlatform"));
                resp.setSourceUrl(getString(p, "sourceUrl"));

                if (p.get("images") instanceof List) {
                    resp.setImages((List<String>) p.get("images"));
                }
                if (p.get("detailImages") instanceof List) {
                    resp.setDetailImages((List<String>) p.get("detailImages"));
                }
                if (p.get("skus") instanceof List) {
                    resp.setSkus((List<Map<String, Object>>) p.get("skus"));
                }
                if (p.get("props") instanceof Map) {
                    resp.setProps((Map<String, String>) p.get("props"));
                }

                results.add(resp);
            }
            return results;
        } catch (Exception e) {
            log.error("AI返回数据解析失败: {}", aiResponse, e);
            throw new BusinessException(ResultCode.AI_PARSE_ERROR);
        }
    }

    private String extractJson(String text) {
        // 提取 JSON 块（可能被 ```json ``` 包裹）
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }

    private String getString(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : null;
    }

    private java.math.BigDecimal getBigDecimal(Map<String, Object> map, String key) {
        Object val = map.get(key);
        if (val == null) return null;
        try {
            return new java.math.BigDecimal(val.toString());
        } catch (Exception e) {
            return null;
        }
    }

    private String loadPromptTemplate(String filename) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("prompts/" + filename)) {
            if (is == null) {
                log.warn("Prompt模板不存在: {}", filename);
                return getDefaultPrompt(filename);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.warn("加载Prompt模板失败: {}", filename, e);
            return getDefaultPrompt(filename);
        }
    }

    private String getDefaultPrompt(String filename) {
        return switch (filename) {
            case "product-analyze.txt" -> """
                你是一个专业的电商商品数据分析助手。请根据用户提供的关键词，生成结构化的商品数据。
                返回格式 (严格JSON):
                {
                  "products": [
                    {
                      "title": "商品标题(不超过60字)",
                      "subTitle": "卖点副标题",
                      "price": 99.00,
                      "originalPrice": 199.00,
                      "description": "商品详细描述",
                      "category": "推荐分类",
                      "images": ["主图URL列表"],
                      "detailImages": ["详情图URL列表"],
                      "skus": [{"name": "颜色", "value": "白色", "price": 99.00, "stock": 100}],
                      "props": {"品牌": "xxx", "材质": "xxx"},
                      "sourcePlatform": "来源平台",
                      "sourceUrl": "原始链接"
                    }
                  ]
                }
                """;
            case "url-analyze.txt" -> """
                你是一个电商商品信息提取助手。请分析给定的商品链接或页面信息，提取结构化商品数据。
                返回格式同商品搜索格式。
                """;
            case "category-match.txt" -> """
                你是淘宝类目匹配专家。根据商品信息返回最适合的淘宝叶子类目。
                返回JSON: {"catId": 类目ID, "catName": "类目路径", "confidence": 0.95}
                """;
            default -> "你是一个专业的电商助手。";
        };
    }
}
