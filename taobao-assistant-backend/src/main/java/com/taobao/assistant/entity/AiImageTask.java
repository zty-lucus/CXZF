package com.taobao.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.taobao.assistant.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_ai_image_task")
public class AiImageTask extends BaseEntity {

    private Long userId;
    private Long productId;
    private Long analysisId;
    private String originalImageUrl;
    private String removedBgUrl;
    private String targetStyle;
    private String customPrompt;
    private Integer status;
    private String errorMessage;
}
