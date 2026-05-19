package com.taobao.assistant.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum AnalysisStatus {

    ANALYZING(0, "分析中"),
    COMPLETED(1, "已完成"),
    FAILED(2, "失败");

    @EnumValue
    private final int code;

    @JsonValue
    private final String desc;

    AnalysisStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
