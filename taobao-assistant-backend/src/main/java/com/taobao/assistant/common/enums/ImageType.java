package com.taobao.assistant.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum ImageType {

    MAIN(1, "主图"),
    DETAIL(2, "详情图"),
    SKU(3, "规格图");

    @EnumValue
    private final int code;

    @JsonValue
    private final String desc;

    ImageType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
