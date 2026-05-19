package com.taobao.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.taobao.assistant.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_search_history")
public class SearchHistory extends BaseEntity {

    private Long userId;
    private String keyword;
    private Integer resultCount;
    private Integer searchType;
    private String sourceUrl;
}
