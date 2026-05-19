package com.taobao.assistant.dto.response;

import lombok.Data;

@Data
public class AiImageResultResponse {

    private Long id;
    private Long taskId;
    private String styleType;
    private String resultImageUrl;
    private Integer width;
    private Integer height;
    private Boolean selected;
    private Boolean appliedToProduct;
}
