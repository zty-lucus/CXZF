package com.taobao.assistant.service;

import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.dto.request.AiImageSelectRequest;
import com.taobao.assistant.dto.request.AiImageUploadRequest;
import com.taobao.assistant.dto.request.PageRequest;
import com.taobao.assistant.dto.response.AiImageTaskResponse;
import org.springframework.web.multipart.MultipartFile;

public interface AiImageService {

    AiImageTaskResponse uploadAndCreateTask(Long userId, MultipartFile file, AiImageUploadRequest request);

    AiImageTaskResponse getTask(Long userId, Long taskId);

    PageResult<AiImageTaskResponse> listTasks(Long userId, PageRequest request);

    void selectResults(Long userId, AiImageSelectRequest request);

    void deleteTask(Long userId, Long taskId);
}
