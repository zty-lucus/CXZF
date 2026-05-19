package com.taobao.assistant.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class CompetitorProductResponse {

    private Long id;
    private String title;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String salesCount;
    private BigDecimal rating;
    private Integer reviewCount;
    private String sourceUrl;
    private String sourcePlatform;
    private List<String> mainImageUrls;
    private List<String> titleKeywords;
    private List<String> sellingPoints;
    private Map<String, Object> imageStyle;
    private String reviewSummary;
}
