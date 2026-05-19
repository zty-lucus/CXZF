package com.taobao.assistant.dto.response;

import lombok.Data;

@Data
public class ImageResponse {

    private Long id;
    private Integer imageType;
    private String originalUrl;
    private String storedUrl;
    private String taobaoUrl;
    private String tmallUrl;
    private String fileName;
    private Long fileSize;
    private Integer width;
    private Integer height;
    private Integer sortOrder;
}
