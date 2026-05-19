package com.taobao.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.taobao.assistant.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_product")
public class Product extends BaseEntity {

    private Long userId;
    private String title;
    private String subTitle;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Long categoryId;
    private Long taobaoCatId;
    private String taobaoCatName;
    private String description;
    private String descriptionText;
    private String sourceUrl;
    private String sourcePlatform;
    private String skuList;
    private String props;
    private Integer status;
    private BigDecimal weight;
    private Integer stockNum;
}
