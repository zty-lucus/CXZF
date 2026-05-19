package com.taobao.assistant.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UrlCollectRequest {

    @NotBlank(message = "URL不能为空")
    private String url;
}
