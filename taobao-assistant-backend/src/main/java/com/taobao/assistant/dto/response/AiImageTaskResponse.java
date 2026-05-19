package com.taobao.assistant.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class AiImageTaskResponse {

    private Long id;
    private Long productId;
    private Long analysisId;
    private String originalImageUrl;
    private String removedBgUrl;
    private String targetStyle;
    private Integer status;
    private String errorMessage;
    private List<AiImageResultResponse> results;
    private LocalDateTime createTime;
}
