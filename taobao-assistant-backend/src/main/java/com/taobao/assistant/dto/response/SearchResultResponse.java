package com.taobao.assistant.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class SearchResultResponse {

    private String searchId;
    private String title;
    private String subTitle;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String description;
    private String category;
    private List<String> images;
    private List<String> detailImages;
    private List<Map<String, Object>> skus;
    private Map<String, String> props;
    private String sourcePlatform;
    private String sourceUrl;
}
