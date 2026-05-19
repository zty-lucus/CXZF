package com.taobao.assistant.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class ProductSaveRequest {

    @NotBlank(message = "商品标题不能为空")
    private String title;

    private String subTitle;

    @NotNull(message = "价格不能为空")
    private BigDecimal price;

    private BigDecimal originalPrice;
    private Long categoryId;
    private Long taobaoCatId;
    private String taobaoCatName;
    private String description;
    private String descriptionText;
    private String sourceUrl;
    private String sourcePlatform;
    private List<Map<String, Object>> skuList;
    private Map<String, String> props;
    private BigDecimal weight;
    private Integer stockNum;
}
