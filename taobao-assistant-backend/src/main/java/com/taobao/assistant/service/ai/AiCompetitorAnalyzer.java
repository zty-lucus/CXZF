package com.taobao.assistant.service.ai;

import com.taobao.assistant.dto.response.CompetitorProductResponse;

import java.util.List;
import java.util.Map;

public interface AiCompetitorAnalyzer {

    /**
     * AI搜索竞品商品数据
     */
    List<CompetitorProductResponse> searchCompetitors(String keyword, String category, int limit);

    /**
     * AI分析竞品图片风格
     */
    Map<String, Object> analyzeImageStyle(List<CompetitorProductResponse> competitors);

    /**
     * AI综合分析竞品数据，生成综合建议
     */
    Map<String, Object> generateComprehensiveAnalysis(
            List<CompetitorProductResponse> competitors,
            Map<String, Object> imageStyleAnalysis
    );
}
