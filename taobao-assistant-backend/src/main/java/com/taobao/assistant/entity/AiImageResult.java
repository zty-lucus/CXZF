package com.taobao.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.taobao.assistant.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_ai_image_result")
public class AiImageResult extends BaseEntity {

    private Long taskId;
    private String styleType;
    private String resultImageUrl;
    private String promptUsed;
    private Integer width;
    private Integer height;
    private Integer selected;
    private Integer appliedToProduct;
}
