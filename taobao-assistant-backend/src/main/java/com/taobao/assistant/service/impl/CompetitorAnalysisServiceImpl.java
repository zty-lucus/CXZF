package com.taobao.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taobao.assistant.common.exception.BusinessException;
import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.common.result.ResultCode;
import com.taobao.assistant.dto.request.CompetitorAnalysisRequest;
import com.taobao.assistant.dto.request.PageRequest;
import com.taobao.assistant.dto.response.CompetitorAnalysisResponse;
import com.taobao.assistant.dto.response.CompetitorProductResponse;
import com.taobao.assistant.entity.CompetitorAnalysis;
import com.taobao.assistant.entity.CompetitorProduct;
import com.taobao.assistant.mapper.CompetitorAnalysisMapper;
import com.taobao.assistant.mapper.CompetitorProductMapper;
import com.taobao.assistant.service.CompetitorAnalysisService;
import com.taobao.assistant.service.ai.AiCompetitorAnalyzer;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class CompetitorAnalysisServiceImpl implements CompetitorAnalysisService {

    private final CompetitorAnalysisMapper analysisMapper;
    private final CompetitorProductMapper productMapper;
    private final AiCompetitorAnalyzer aiCompetitorAnalyzer;
    private final ObjectMapper objectMapper;
    private final CompetitorAnalysisServiceImpl self;

    @Autowired
    public CompetitorAnalysisServiceImpl(CompetitorAnalysisMapper analysisMapper,
                                         CompetitorProductMapper productMapper,
                                         AiCompetitorAnalyzer aiCompetitorAnalyzer,
                                         ObjectMapper objectMapper,
                                         @Lazy CompetitorAnalysisServiceImpl self) {
        this.analysisMapper = analysisMapper;
        this.productMapper = productMapper;
        this.aiCompetitorAnalyzer = aiCompetitorAnalyzer;
        this.objectMapper = objectMapper;
        this.self = self;
    }

    @Override
    public CompetitorAnalysisResponse createAnalysis(Long userId, CompetitorAnalysisRequest request) {
        CompetitorAnalysis analysis = new CompetitorAnalysis();
        analysis.setUserId(userId);
        analysis.setKeyword(request.getKeyword());
        analysis.setCategory(request.getCategory());
        analysis.setProductId(request.getProductId());
        analysis.setCompetitorCount(request.getLimit());
        analysis.setStatus(0);
        analysisMapper.insert(analysis);

        self.executeAnalysis(analysis.getId(), request.getKeyword(), request.getCategory(), request.getLimit());

        return buildResponse(analysis, null);
    }

    @Async("competitorAnalysisExecutor")
    public void executeAnalysis(Long analysisId, String keyword, String category, int limit) {
        try {
            // Step 1: 搜索竞品
            List<CompetitorProductResponse> competitors = aiCompetitorAnalyzer.searchCompetitors(keyword, category, limit);

            // Step 2: 保存竞品到数据库
            for (CompetitorProductResponse comp : competitors) {
                CompetitorProduct entity = new CompetitorProduct();
                entity.setAnalysisId(analysisId);
                entity.setTitle(comp.getTitle());
                entity.setPrice(comp.getPrice());
                entity.setOriginalPrice(comp.getOriginalPrice());
                entity.setSalesCount(comp.getSalesCount());
                entity.setRating(comp.getRating());
                entity.setReviewCount(comp.getReviewCount());
                entity.setSourceUrl(comp.getSourceUrl());
                entity.setSourcePlatform(comp.getSourcePlatform());
                entity.setReviewSummary(comp.getReviewSummary());
                entity.setMainImageUrls(toJson(comp.getMainImageUrls()));
                entity.setTitleKeywords(toJson(comp.getTitleKeywords()));
                entity.setSellingPoints(toJson(comp.getSellingPoints()));
                productMapper.insert(entity);
            }

            // Step 3: 分析图片风格
            Map<String, Object> imageStyleAnalysis = aiCompetitorAnalyzer.analyzeImageStyle(competitors);

            // Step 4: 综合分析
            Map<String, Object> comprehensiveAnalysis = aiCompetitorAnalyzer.generateComprehensiveAnalysis(competitors, imageStyleAnalysis);

            // Step 5: 更新分析记录
            CompetitorAnalysis update = new CompetitorAnalysis();
            update.setId(analysisId);
            update.setCompetitorCount(competitors.size());
            update.setImageStyleSummary(toJson(imageStyleAnalysis));
            update.setTitleKeywordSummary(toJson(comprehensiveAnalysis.get("titleKeywords")));
            update.setPricingSummary(toJson(comprehensiveAnalysis.get("pricing")));
            update.setSellingPointsSummary(toJson(comprehensiveAnalysis.get("sellingPoints")));
            update.setReviewHighlights(toJson(comprehensiveAnalysis.get("reviewHighlights")));
            update.setOverallSuggestion(getString(comprehensiveAnalysis, "overallSuggestion"));
            update.setStatus(1);
            analysisMapper.updateById(update);

        } catch (Exception e) {
            log.error("竞品分析失败: analysisId={}", analysisId, e);
            CompetitorAnalysis failUpdate = new CompetitorAnalysis();
            failUpdate.setId(analysisId);
            failUpdate.setStatus(2);
            failUpdate.setErrorMessage(e.getMessage());
            analysisMapper.updateById(failUpdate);
        }
    }

    @Override
    public CompetitorAnalysisResponse getAnalysis(Long userId, Long analysisId) {
        CompetitorAnalysis analysis = analysisMapper.selectOne(
                new LambdaQueryWrapper<CompetitorAnalysis>()
                        .eq(CompetitorAnalysis::getId, analysisId)
                        .eq(CompetitorAnalysis::getUserId, userId)
        );
        if (analysis == null) {
            throw new BusinessException(ResultCode.ANALYSIS_NOT_FOUND);
        }

        List<CompetitorProduct> products = productMapper.selectList(
                new LambdaQueryWrapper<CompetitorProduct>()
                        .eq(CompetitorProduct::getAnalysisId, analysisId)
                        .orderByAsc(CompetitorProduct::getId)
        );

        return buildResponse(analysis, products);
    }

    @Override
    public PageResult<CompetitorAnalysisResponse> listAnalyses(Long userId, PageRequest request) {
        Page<CompetitorAnalysis> page = new Page<>(request.getPage(), request.getSize());
        LambdaQueryWrapper<CompetitorAnalysis> wrapper = new LambdaQueryWrapper<CompetitorAnalysis>()
                .eq(CompetitorAnalysis::getUserId, userId)
                .orderByDesc(CompetitorAnalysis::getCreateTime);

        if (request.getKeyword() != null && !request.getKeyword().isEmpty()) {
            wrapper.like(CompetitorAnalysis::getKeyword, request.getKeyword());
        }

        Page<CompetitorAnalysis> result = analysisMapper.selectPage(page, wrapper);

        List<CompetitorAnalysisResponse> list = new ArrayList<>();
        for (CompetitorAnalysis a : result.getRecords()) {
            list.add(buildResponse(a, null));
        }

        return new PageResult<>(result.getTotal(), list, result.getCurrent(), result.getSize());
    }

    @Override
    public void deleteAnalysis(Long userId, Long analysisId) {
        CompetitorAnalysis analysis = analysisMapper.selectOne(
                new LambdaQueryWrapper<CompetitorAnalysis>()
                        .eq(CompetitorAnalysis::getId, analysisId)
                        .eq(CompetitorAnalysis::getUserId, userId)
        );
        if (analysis == null) {
            throw new BusinessException(ResultCode.ANALYSIS_NOT_FOUND);
        }

        // 删除关联的竞品商品
        productMapper.delete(new LambdaQueryWrapper<CompetitorProduct>()
                .eq(CompetitorProduct::getAnalysisId, analysisId));
        // 删除分析记录
        analysisMapper.deleteById(analysisId);
    }

    private CompetitorAnalysisResponse buildResponse(CompetitorAnalysis analysis, List<CompetitorProduct> products) {
        CompetitorAnalysisResponse resp = new CompetitorAnalysisResponse();
        resp.setId(analysis.getId());
        resp.setKeyword(analysis.getKeyword());
        resp.setCategory(analysis.getCategory());
        resp.setProductId(analysis.getProductId());
        resp.setCompetitorCount(analysis.getCompetitorCount());
        resp.setStatus(analysis.getStatus());
        resp.setOverallSuggestion(analysis.getOverallSuggestion());
        resp.setErrorMessage(analysis.getErrorMessage());
        resp.setCreateTime(analysis.getCreateTime());

        resp.setImageStyleSummary(parseJsonMap(analysis.getImageStyleSummary()));
        resp.setTitleKeywordSummary(parseJsonMap(analysis.getTitleKeywordSummary()));
        resp.setPricingSummary(parseJsonMap(analysis.getPricingSummary()));
        resp.setSellingPointsSummary(parseJsonMap(analysis.getSellingPointsSummary()));
        resp.setReviewHighlights(parseJsonMap(analysis.getReviewHighlights()));

        if (products != null) {
            List<CompetitorProductResponse> compList = new ArrayList<>();
            for (CompetitorProduct p : products) {
                CompetitorProductResponse comp = new CompetitorProductResponse();
                comp.setId(p.getId());
                comp.setTitle(p.getTitle());
                comp.setPrice(p.getPrice());
                comp.setOriginalPrice(p.getOriginalPrice());
                comp.setSalesCount(p.getSalesCount());
                comp.setRating(p.getRating());
                comp.setReviewCount(p.getReviewCount());
                comp.setSourceUrl(p.getSourceUrl());
                comp.setSourcePlatform(p.getSourcePlatform());
                comp.setReviewSummary(p.getReviewSummary());
                comp.setMainImageUrls(parseJsonList(p.getMainImageUrls()));
                comp.setTitleKeywords(parseJsonList(p.getTitleKeywords()));
                comp.setSellingPoints(parseJsonList(p.getSellingPoints()));
                comp.setImageStyle(parseJsonMap(p.getImageStyle()));
                compList.add(comp);
            }
            resp.setCompetitors(compList);
        }

        return resp;
    }

    private String toJson(Object obj) {
        if (obj == null) return null;
        try { return objectMapper.writeValueAsString(obj); } catch (Exception e) { return null; }
    }

    private Map<String, Object> parseJsonMap(String json) {
        if (json == null || json.isEmpty()) return null;
        try { return objectMapper.readValue(json, new TypeReference<>() {}); } catch (Exception e) { return null; }
    }

    private List<String> parseJsonList(String json) {
        if (json == null || json.isEmpty()) return null;
        try { return objectMapper.readValue(json, new TypeReference<>() {}); } catch (Exception e) { return null; }
    }

    private String getString(Map<String, Object> map, String key) {
        if (map == null) return null;
        Object val = map.get(key);
        return val != null ? val.toString() : null;
    }
}
