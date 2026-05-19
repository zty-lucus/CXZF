package com.taobao.assistant.common.result;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class PageResult<T> implements Serializable {

    private long total;
    private List<T> list;
    private long page;
    private long size;

    public PageResult(long total, List<T> list, long page, long size) {
        this.total = total;
        this.list = list;
        this.page = page;
        this.size = size;
    }
}
