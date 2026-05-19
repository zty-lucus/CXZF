package com.taobao.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.taobao.assistant.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_competitor_product")
public class CompetitorProduct extends BaseEntity {

    private Long analysisId;
    private String title;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String salesCount;
    private BigDecimal rating;
    private Integer reviewCount;
    private String sourceUrl;
    private String sourcePlatform;
    private String mainImageUrls;
    private String titleKeywords;
    private String sellingPoints;
    private String imageStyle;
    private String reviewSummary;
}
