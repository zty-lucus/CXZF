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
import com.taobao.assistant.dto.response.CompetitorProductResponse;
import com.taobao.assistant.service.ai.AiCompetitorAnalyzer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.ai.provider", havingValue = "dashscope")
public class QwenCompetitorAnalyzer implements AiCompetitorAnalyzer {

    @Value("${app.ai.api-key}")
    private String apiKey;

    @Value("${app.ai.model}")
    private String model;

    private final ObjectMapper objectMapper;

    @Override
    public List<CompetitorProductResponse> searchCompetitors(String keyword, String category, int limit) {
        String systemPrompt = loadPromptTemplate("competitor-search.txt");
        String userPrompt = String.format(
                "请搜索并分析以下关键词的竞品商品，返回%d条结果。\n关键词: %s\n%s",
                limit, keyword,
                category != null ? "商品类目: " + category : ""
        );

        String response = callAi(systemPrompt, userPrompt);
        return parseCompetitors(response);
    }

    @Override
    public Map<String, Object> analyzeImageStyle(List<CompetitorProductResponse> competitors) {
        String systemPrompt = loadPromptTemplate("competitor-image-style.txt");
        StringBuilder sb = new StringBuilder("请分析以下竞品商品的主图风格:\n\n");
        for (int i = 0; i < competitors.size(); i++) {
            CompetitorProductResponse c = competitors.get(i);
            sb.append(String.format("竞品%d: %s\n图片: %s\n\n", i + 1, c.getTitle(),
                    c.getMainImageUrls() != null ? String.join(", ", c.getMainImageUrls()) : "无"));
        }

        String response = callAi(systemPrompt, sb.toString());
        return parseJsonMap(response);
    }

    @Override
    public Map<String, Object> generateComprehensiveAnalysis(
            List<CompetitorProductResponse> competitors,
            Map<String, Object> imageStyleAnalysis) {
        String systemPrompt = loadPromptTemplate("competitor-analysis.txt");
        StringBuilder sb = new StringBuilder("竞品数据:\n\n");
        for (int i = 0; i < competitors.size(); i++) {
            CompetitorProductResponse c = competitors.get(i);
            sb.append(String.format("竞品%d:\n  标题: %s\n  价格: %s\n  销量: %s\n  评分: %s\n  卖点: %s\n  评价摘要: %s\n\n",
                    i + 1, c.getTitle(), c.getPrice(), c.getSalesCount(), c.getRating(),
                    c.getSellingPoints() != null ? String.join(", ", c.getSellingPoints()) : "",
                    c.getReviewSummary()));
        }
        if (imageStyleAnalysis != null) {
            sb.append("\n图片风格分析:\n").append(imageStyleAnalysis);
        }

        String response = callAi(systemPrompt, sb.toString());
        return parseJsonMap(response);
    }

    private String callAi(String systemPrompt, String userPrompt) {
        try {
            Generation gen = new Generation();

            List<Message> messages = new ArrayList<>();
            messages.add(Message.builder().role(Role.SYSTEM.getValue()).content(systemPrompt).build());
            messages.add(Message.builder().role(Role.USER.getValue()).content(userPrompt).build());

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

    private List<CompetitorProductResponse> parseCompetitors(String aiResponse) {
        try {
            String json = extractJson(aiResponse);
            Map<String, Object> root = objectMapper.readValue(json, new TypeReference<>() {});

            Object competitorsObj = root.get("competitors");
            if (competitorsObj == null) {
                return objectMapper.readValue(json, new TypeReference<List<CompetitorProductResponse>>() {});
            }

            List<Map<String, Object>> competitors = objectMapper.convertValue(competitorsObj, new TypeReference<>() {});
            List<CompetitorProductResponse> results = new ArrayList<>();

            for (Map<String, Object> c : competitors) {
                CompetitorProductResponse resp = new CompetitorProductResponse();
                resp.setTitle(getString(c, "title"));
                resp.setPrice(getBigDecimal(c, "price"));
                resp.setOriginalPrice(getBigDecimal(c, "originalPrice"));
                resp.setSalesCount(getString(c, "salesCount"));
                resp.setRating(getBigDecimal(c, "rating"));
                resp.setReviewCount(getInteger(c, "reviewCount"));
                resp.setSourceUrl(getString(c, "sourceUrl"));
                resp.setSourcePlatform(getString(c, "sourcePlatform"));
                resp.setReviewSummary(getString(c, "reviewSummary"));

                resp.setMainImageUrls(toStringList(c.get("mainImageUrls")));
                resp.setTitleKeywords(toStringList(c.get("titleKeywords")));
                resp.setSellingPoints(toStringList(c.get("sellingPoints")));

                results.add(resp);
            }
            return results;
        } catch (Exception e) {
            log.error("AI竞品数据解析失败: {}", aiResponse, e);
            throw new BusinessException(ResultCode.AI_PARSE_ERROR);
        }
    }

    private Map<String, Object> parseJsonMap(String aiResponse) {
        try {
            String json = extractJson(aiResponse);
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            log.error("AI返回JSON解析失败: {}", aiResponse, e);
            throw new BusinessException(ResultCode.AI_PARSE_ERROR);
        }
    }

    private String extractJson(String text) {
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

    private BigDecimal getBigDecimal(Map<String, Object> map, String key) {
        Object val = map.get(key);
        if (val == null) return null;
        try { return new BigDecimal(val.toString()); } catch (Exception e) { return null; }
    }

    private Integer getInteger(Map<String, Object> map, String key) {
        Object val = map.get(key);
        if (val == null) return null;
        try { return Integer.parseInt(val.toString()); } catch (Exception e) { return null; }
    }

    @SuppressWarnings("unchecked")
    private List<String> toStringList(Object obj) {
        if (!(obj instanceof List<?> list)) return null;
        List<String> result = new ArrayList<>();
        for (Object item : list) {
            result.add(item != null ? item.toString() : null);
        }
        return result;
    }

    private String loadPromptTemplate(String filename) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("prompts/" + filename)) {
            if (is == null) return getDefaultPrompt(filename);
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return getDefaultPrompt(filename);
        }
    }

    private String getDefaultPrompt(String filename) {
        return switch (filename) {
            case "competitor-search.txt" -> "你是一个专业的电商竞品分析助手。请根据关键词生成竞品数据，返回JSON格式。";
            case "competitor-image-style.txt" -> "你是电商视觉设计分析专家。请分析竞品图片风格，返回JSON格式。";
            case "competitor-analysis.txt" -> "你是资深电商运营专家。请分析竞品数据并给出综合建议，返回JSON格式。";
            default -> "你是一个专业的电商助手。";
        };
    }
}
