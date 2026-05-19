package com.taobao.assistant.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum UploadStatus {

    UPLOADING(0, "上传中"),
    SUCCESS(1, "成功"),
    FAILED(2, "失败");

    @EnumValue
    private final int code;

    @JsonValue
    private final String desc;

    UploadStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
