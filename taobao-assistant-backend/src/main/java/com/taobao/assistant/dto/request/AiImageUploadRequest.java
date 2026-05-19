package com.taobao.assistant.dto.request;

import lombok.Data;

@Data
public class AiImageUploadRequest {

    private Long productId;
    private Long analysisId;
    private String targetStyle = "white_bg";
    private String customPrompt;
}
