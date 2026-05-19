package com.taobao.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.taobao.assistant.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_competitor_analysis")
public class CompetitorAnalysis extends BaseEntity {

    private Long userId;
    private String keyword;
    private String category;
    private Long productId;
    private Integer competitorCount;
    private String imageStyleSummary;
    private String titleKeywordSummary;
    private String pricingSummary;
    private String sellingPointsSummary;
    private String reviewHighlights;
    private String overallSuggestion;
    private Integer status;
    private String errorMessage;
}
