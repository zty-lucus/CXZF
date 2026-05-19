package com.taobao.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.taobao.assistant.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_taobao_auth")
public class TaobaoAuth extends BaseEntity {

    private Long userId;
    private String platform; // "taobao" 或 "tmall"
    private String taobaoNick;
    private Long taobaoUserId;
    private String appKey;
    private String accessToken;
    private String refreshToken;
    private LocalDateTime tokenExpire;
    private LocalDateTime refreshExpire;
    private String authScope;
    private Integer status;
}
