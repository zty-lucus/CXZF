package com.taobao.assistant.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class CompetitorAnalysisResponse {

    private Long id;
    private String keyword;
    private String category;
    private Long productId;
    private Integer competitorCount;
    private Integer status;

    private Map<String, Object> imageStyleSummary;
    private Map<String, Object> titleKeywordSummary;
    private Map<String, Object> pricingSummary;
    private Map<String, Object> sellingPointsSummary;
    private Map<String, Object> reviewHighlights;
    private String overallSuggestion;

    private List<CompetitorProductResponse> competitors;
    private String errorMessage;
    private LocalDateTime createTime;
}
