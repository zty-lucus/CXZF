package com.taobao.assistant.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AiImageSelectRequest {

    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    @NotEmpty(message = "请选择至少一个结果")
    private List<Long> selectedResultIds;

    private Boolean applyToProduct = false;
}
