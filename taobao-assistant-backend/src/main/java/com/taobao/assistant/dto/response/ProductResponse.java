package com.taobao.assistant.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProductResponse {

    private Long id;
    private String title;
    private String subTitle;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Long categoryId;
    private String taobaoCatName;
    private String description;
    private String sourcePlatform;
    private Integer status;
    private Integer stockNum;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 主图URL列表
    private List<String> mainImages;
}
