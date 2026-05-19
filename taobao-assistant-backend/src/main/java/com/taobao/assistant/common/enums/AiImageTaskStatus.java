package com.taobao.assistant.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum AiImageTaskStatus {

    PENDING(0, "待处理"),
    REMOVING_BG(1, "抠图中"),
    GENERATING(2, "生成中"),
    COMPLETED(3, "已完成"),
    FAILED(4, "失败");

    @EnumValue
    private final int code;

    @JsonValue
    private final String desc;

    AiImageTaskStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
