package com.taobao.assistant.dto.request;

import lombok.Data;

@Data
public class PageRequest {

    private Integer page = 1;
    private Integer size = 20;
    private String keyword;
    private Integer status;
    private Long categoryId;
}
