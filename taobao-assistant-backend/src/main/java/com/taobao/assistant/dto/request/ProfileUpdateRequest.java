package com.taobao.assistant.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileUpdateRequest {

    @Size(max = 100, message = "昵称不能超过100个字符")
    private String nickname;

    private String email;

    private String avatar;
}
