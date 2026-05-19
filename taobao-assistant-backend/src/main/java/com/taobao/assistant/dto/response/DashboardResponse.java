package com.taobao.assistant.dto.response;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DashboardResponse {

    private long totalProducts;
    private long draftCount;
    private long pendingCount;
    private long uploadedCount;
    private long failedCount;
    private List<ProductResponse> recentProducts;
}
