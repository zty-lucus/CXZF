package com.taobao.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.taobao.assistant.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_system_config")
public class SystemConfig extends BaseEntity {

    private String configKey;
    private String configValue;
    private String configDesc;
    private String configType;
}
