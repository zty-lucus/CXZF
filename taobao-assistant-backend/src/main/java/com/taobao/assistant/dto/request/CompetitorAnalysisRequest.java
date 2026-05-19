package com.taobao.assistant.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CompetitorAnalysisRequest {

    @NotBlank(message = "关键词不能为空")
    private String keyword;

    private String category;
    private Long productId;
    private Integer limit = 5;
}
