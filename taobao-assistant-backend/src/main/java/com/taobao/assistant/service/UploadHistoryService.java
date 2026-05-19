package com.taobao.assistant.service;

import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.entity.UploadHistory;

public interface UploadHistoryService {

    void recordUpload(Long userId, Long productId, Long taobaoNumIid, int status, String errorMsg, String requestData, String responseData);

    PageResult<UploadHistory> getHistory(Long userId, Integer status, int page, int size);

    void deleteHistory(Long userId, Long id);
}
