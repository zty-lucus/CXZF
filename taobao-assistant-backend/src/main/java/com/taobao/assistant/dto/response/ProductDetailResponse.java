package com.taobao.assistant.dto.response;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductDetailResponse extends ProductResponse {

    private String descriptionText;
    private String sourceUrl;
    private String skuListJson;
    private String propsJson;
    private BigDecimal weight;

    // 图片列表
    private List<ImageResponse> mainImageList;
    private List<ImageResponse> detailImageList;
}
