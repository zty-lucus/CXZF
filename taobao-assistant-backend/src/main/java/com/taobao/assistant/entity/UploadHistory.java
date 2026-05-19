package com.taobao.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.taobao.assistant.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_upload_history")
public class UploadHistory extends BaseEntity {

    private Long userId;
    private Long productId;
    private Long taobaoNumIid;
    private String taobaoOuterId;
    private Integer uploadStatus;
    private String errorMessage;
    private String requestData;
    private String responseData;
    private LocalDateTime uploadTime;
}
