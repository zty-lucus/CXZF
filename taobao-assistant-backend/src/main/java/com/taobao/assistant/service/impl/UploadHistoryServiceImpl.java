package com.taobao.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.entity.UploadHistory;
import com.taobao.assistant.mapper.UploadHistoryMapper;
import com.taobao.assistant.service.UploadHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UploadHistoryServiceImpl implements UploadHistoryService {

    private final UploadHistoryMapper uploadHistoryMapper;

    @Override
    public void recordUpload(Long userId, Long productId, Long taobaoNumIid, int status, String errorMsg, String requestData, String responseData) {
        UploadHistory history = new UploadHistory();
        history.setUserId(userId);
        history.setProductId(productId);
        history.setTaobaoNumIid(taobaoNumIid);
        history.setUploadStatus(status);
        history.setErrorMessage(errorMsg);
        history.setRequestData(requestData);
        history.setResponseData(responseData);
        history.setUploadTime(LocalDateTime.now());
        uploadHistoryMapper.insert(history);
    }

    @Override
    public PageResult<UploadHistory> getHistory(Long userId, Integer status, int page, int size) {
        Page<UploadHistory> p = new Page<>(page, size);
        LambdaQueryWrapper<UploadHistory> wrapper = new LambdaQueryWrapper<UploadHistory>()
                .eq(UploadHistory::getUserId, userId)
                .eq(status != null, UploadHistory::getUploadStatus, status)
                .orderByDesc(UploadHistory::getCreateTime);
        Page<UploadHistory> result = uploadHistoryMapper.selectPage(p, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
    }

    @Override
    public void deleteHistory(Long userId, Long id) {
        UploadHistory history = uploadHistoryMapper.selectById(id);
        if (history != null && history.getUserId().equals(userId)) {
            uploadHistoryMapper.deleteById(id);
        }
    }
}
