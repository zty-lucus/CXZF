package com.taobao.assistant.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CollectResultRequest {

    @NotBlank(message = "搜索结果ID不能为空")
    private String searchResultId;

    private Long categoryId;
}
