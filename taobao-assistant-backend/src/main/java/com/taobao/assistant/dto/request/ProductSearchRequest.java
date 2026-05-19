package com.taobao.assistant.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProductSearchRequest {

    @NotBlank(message = "搜索关键词不能为空")
    private String keyword;

    private String platform;

    private Integer limit = 5;
}
