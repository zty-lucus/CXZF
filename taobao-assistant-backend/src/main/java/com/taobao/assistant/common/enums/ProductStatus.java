package com.taobao.assistant.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum ProductStatus {

    DRAFT(0, "草稿"),
    PENDING_UPLOAD(1, "待上传"),
    UPLOADING(2, "上传中"),
    UPLOADED(3, "已上传"),
    UPLOAD_FAILED(4, "上传失败");

    @EnumValue
    private final int code;

    @JsonValue
    private final String desc;

    ProductStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
