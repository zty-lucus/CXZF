package com.taobao.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.taobao.assistant.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_product_image")
public class ProductImage extends BaseEntity {

    private Long productId;
    private Integer imageType;
    private String originalUrl;
    private String localPath;
    private String storedUrl;
    private String taobaoUrl;
    private String tmallUrl;
    private String fileName;
    private Long fileSize;
    private Integer width;
    private Integer height;
    private Integer sortOrder;
}
