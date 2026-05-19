package com.taobao.assistant.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum ImageStyleType {

    WHITE_BG("white_bg", "白底图"),
    LIFESTYLE("lifestyle", "场景图"),
    GRADIENT("gradient", "渐变背景"),
    CUSTOM("custom", "自定义");

    @EnumValue
    private final String code;

    @JsonValue
    private final String desc;

    ImageStyleType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
