package com.taobao.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taobao.assistant.common.exception.BusinessException;
import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.common.result.ResultCode;
import com.taobao.assistant.dto.request.AiImageSelectRequest;
import com.taobao.assistant.dto.request.AiImageUploadRequest;
import com.taobao.assistant.dto.request.PageRequest;
import com.taobao.assistant.dto.response.AiImageResultResponse;
import com.taobao.assistant.dto.response.AiImageTaskResponse;
import com.taobao.assistant.entity.AiImageResult;
import com.taobao.assistant.entity.AiImageTask;
import com.taobao.assistant.entity.CompetitorAnalysis;
import com.taobao.assistant.entity.ProductImage;
import com.taobao.assistant.mapper.AiImageResultMapper;
import com.taobao.assistant.mapper.AiImageTaskMapper;
import com.taobao.assistant.mapper.CompetitorAnalysisMapper;
import com.taobao.assistant.mapper.ProductImageMapper;
import com.taobao.assistant.service.AiImageService;
import com.taobao.assistant.service.ai.AiImageGenerator;
import com.taobao.assistant.service.storage.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AiImageServiceImpl implements AiImageService {

    private final AiImageTaskMapper taskMapper;
    private final AiImageResultMapper resultMapper;
    private final CompetitorAnalysisMapper analysisMapper;
    private final ProductImageMapper productImageMapper;
    private final AiImageGenerator aiImageGenerator;
    private final FileStorageService fileStorageService;
    private final ObjectMapper objectMapper;
    private final AiImageServiceImpl self;

    @Autowired
    public AiImageServiceImpl(AiImageTaskMapper taskMapper,
                              AiImageResultMapper resultMapper,
                              CompetitorAnalysisMapper analysisMapper,
                              ProductImageMapper productImageMapper,
                              AiImageGenerator aiImageGenerator,
                              FileStorageService fileStorageService,
                              ObjectMapper objectMapper,
                              @Lazy AiImageServiceImpl self) {
        this.taskMapper = taskMapper;
        this.resultMapper = resultMapper;
        this.analysisMapper = analysisMapper;
        this.productImageMapper = productImageMapper;
        this.aiImageGenerator = aiImageGenerator;
        this.fileStorageService = fileStorageService;
        this.objectMapper = objectMapper;
        this.self = self;
    }

    @Override
    public AiImageTaskResponse uploadAndCreateTask(Long userId, MultipartFile file, AiImageUploadRequest request) {
        // 存储上传的原始图片
        String originalUrl = fileStorageService.store(file, "ai-image/original");

        // 创建任务记录
        AiImageTask task = new AiImageTask();
        task.setUserId(userId);
        task.setProductId(request.getProductId());
        task.setAnalysisId(request.getAnalysisId());
        task.setOriginalImageUrl(originalUrl);
        task.setTargetStyle(request.getTargetStyle());
        task.setCustomPrompt(request.getCustomPrompt());
        task.setStatus(0);
        taskMapper.insert(task);

        // 异步执行AI处理
        self.executeImageTask(task.getId(), originalUrl, request.getTargetStyle(),
                request.getCustomPrompt(), request.getAnalysisId());

        return buildTaskResponse(task, null);
    }

    @Async("aiImageExecutor")
    public void executeImageTask(Long taskId, String originalUrl, String targetStyle,
                                  String customPrompt, Long analysisId) {
        try {
            // Step 1: 抠图
            AiImageTask bgUpdate = new AiImageTask();
            bgUpdate.setId(taskId);
            bgUpdate.setStatus(1);
            taskMapper.updateById(bgUpdate);

            String removedBgUrl = aiImageGenerator.removeBackground(originalUrl);

            AiImageTask bgDone = new AiImageTask();
            bgDone.setId(taskId);
            bgDone.setRemovedBgUrl(removedBgUrl);
            bgDone.setStatus(2);
            taskMapper.updateById(bgDone);

            // Step 2: 获取竞品风格参考（如果有）
            String stylePrompt = null;
            if (analysisId != null) {
                CompetitorAnalysis analysis = analysisMapper.selectById(analysisId);
                if (analysis != null && analysis.getImageStyleSummary() != null) {
                    stylePrompt = buildStylePromptFromAnalysis(analysis.getImageStyleSummary());
                }
            }

            // Step 3: 生成多版本主图
            List<String> stylesToGenerate = "custom".equals(targetStyle)
                    ? List.of("custom")
                    : List.of(targetStyle);

            for (String style : stylesToGenerate) {
                String prompt = "custom".equals(style) ? customPrompt : stylePrompt;
                List<String> generatedUrls = aiImageGenerator.generateProductImages(
                        removedBgUrl, style, prompt, null);

                for (String url : generatedUrls) {
                    AiImageResult result = new AiImageResult();
                    result.setTaskId(taskId);
                    result.setStyleType(style);
                    result.setResultImageUrl(url);
                    result.setSelected(0);
                    result.setAppliedToProduct(0);
                    resultMapper.insert(result);
                }
            }

            // Step 4: 完成
            AiImageTask done = new AiImageTask();
            done.setId(taskId);
            done.setStatus(3);
            taskMapper.updateById(done);

        } catch (Exception e) {
            log.error("AI改图任务失败: taskId={}", taskId, e);
            AiImageTask fail = new AiImageTask();
            fail.setId(taskId);
            fail.setStatus(4);
            fail.setErrorMessage(e.getMessage());
            taskMapper.updateById(fail);
        }
    }

    @Override
    public AiImageTaskResponse getTask(Long userId, Long taskId) {
        AiImageTask task = taskMapper.selectOne(
                new LambdaQueryWrapper<AiImageTask>()
                        .eq(AiImageTask::getId, taskId)
                        .eq(AiImageTask::getUserId, userId)
        );
        if (task == null) {
            throw new BusinessException(ResultCode.AI_IMAGE_TASK_NOT_FOUND);
        }

        List<AiImageResult> results = resultMapper.selectList(
                new LambdaQueryWrapper<AiImageResult>()
                        .eq(AiImageResult::getTaskId, taskId)
                        .orderByAsc(AiImageResult::getId)
        );

        return buildTaskResponse(task, results);
    }

    @Override
    public PageResult<AiImageTaskResponse> listTasks(Long userId, PageRequest request) {
        Page<AiImageTask> page = new Page<>(request.getPage(), request.getSize());
        Page<AiImageTask> result = taskMapper.selectPage(page,
                new LambdaQueryWrapper<AiImageTask>()
                        .eq(AiImageTask::getUserId, userId)
                        .orderByDesc(AiImageTask::getCreateTime)
        );

        List<AiImageTaskResponse> list = new ArrayList<>();
        for (AiImageTask t : result.getRecords()) {
            list.add(buildTaskResponse(t, null));
        }

        return new PageResult<>(result.getTotal(), list, result.getCurrent(), result.getSize());
    }

    @Override
    public void selectResults(Long userId, AiImageSelectRequest request) {
        AiImageTask task = taskMapper.selectOne(
                new LambdaQueryWrapper<AiImageTask>()
                        .eq(AiImageTask::getId, request.getTaskId())
                        .eq(AiImageTask::getUserId, userId)
        );
        if (task == null) {
            throw new BusinessException(ResultCode.AI_IMAGE_TASK_NOT_FOUND);
        }

        // 标记选中的结果（校验归属）
        for (Long resultId : request.getSelectedResultIds()) {
            AiImageResult result = resultMapper.selectById(resultId);
            if (result == null || !result.getTaskId().equals(task.getId())) {
                throw new BusinessException(ResultCode.FORBIDDEN);
            }
            AiImageResult update = new AiImageResult();
            update.setId(resultId);
            update.setSelected(1);
            resultMapper.updateById(update);
        }

        // 如果需要应用到商品
        if (Boolean.TRUE.equals(request.getApplyToProduct()) && task.getProductId() != null) {
            for (Long resultId : request.getSelectedResultIds()) {
                AiImageResult imgResult = resultMapper.selectById(resultId);
                if (imgResult != null) {
                    // 创建商品主图记录
                    ProductImage productImage = new ProductImage();
                    productImage.setProductId(task.getProductId());
                    productImage.setImageType(1); // 主图
                    productImage.setStoredUrl(imgResult.getResultImageUrl());
                    productImage.setOriginalUrl(task.getOriginalImageUrl());
                    productImageMapper.insert(productImage);

                    // 标记已应用
                    AiImageResult applied = new AiImageResult();
                    applied.setId(resultId);
                    applied.setAppliedToProduct(1);
                    resultMapper.updateById(applied);
                }
            }
        }
    }

    @Override
    public void deleteTask(Long userId, Long taskId) {
        AiImageTask task = taskMapper.selectOne(
                new LambdaQueryWrapper<AiImageTask>()
                        .eq(AiImageTask::getId, taskId)
                        .eq(AiImageTask::getUserId, userId)
        );
        if (task == null) {
            throw new BusinessException(ResultCode.AI_IMAGE_TASK_NOT_FOUND);
        }

        // 删除关联结果
        resultMapper.delete(new LambdaQueryWrapper<AiImageResult>()
                .eq(AiImageResult::getTaskId, taskId));
        // 删除任务
        taskMapper.deleteById(taskId);
    }

    private AiImageTaskResponse buildTaskResponse(AiImageTask task, List<AiImageResult> results) {
        AiImageTaskResponse resp = new AiImageTaskResponse();
        resp.setId(task.getId());
        resp.setProductId(task.getProductId());
        resp.setAnalysisId(task.getAnalysisId());
        resp.setOriginalImageUrl(task.getOriginalImageUrl());
        resp.setRemovedBgUrl(task.getRemovedBgUrl());
        resp.setTargetStyle(task.getTargetStyle());
        resp.setStatus(task.getStatus());
        resp.setErrorMessage(task.getErrorMessage());
        resp.setCreateTime(task.getCreateTime());

        if (results != null) {
            List<AiImageResultResponse> resultResps = new ArrayList<>();
            for (AiImageResult r : results) {
                AiImageResultResponse rr = new AiImageResultResponse();
                rr.setId(r.getId());
                rr.setTaskId(r.getTaskId());
                rr.setStyleType(r.getStyleType());
                rr.setResultImageUrl(r.getResultImageUrl());
                rr.setWidth(r.getWidth());
                rr.setHeight(r.getHeight());
                rr.setSelected(Integer.valueOf(1).equals(r.getSelected()));
                rr.setAppliedToProduct(Integer.valueOf(1).equals(r.getAppliedToProduct()));
                resultResps.add(rr);
            }
            resp.setResults(resultResps);
        }

        return resp;
    }

    @SuppressWarnings("unchecked")
    private String buildStylePromptFromAnalysis(String imageStyleSummary) {
        try {
            Map<String, Object> summary = objectMapper.readValue(imageStyleSummary, Map.class);
            StringBuilder sb = new StringBuilder();

            if (summary.containsKey("dominantStyle")) {
                sb.append("Style: ").append(summary.get("dominantStyle")).append(". ");
            }
            if (summary.containsKey("recommendedApproach")) {
                sb.append(summary.get("recommendedApproach")).append(". ");
            }
            if (summary.containsKey("keyTrends") && summary.get("keyTrends") instanceof List<?> trends) {
                sb.append("Key elements: ").append(String.join(", ", trends.stream()
                        .map(Object::toString).toList())).append(". ");
            }

            String result = sb.toString().trim();
            return result.isEmpty() ? null : result;
        } catch (Exception e) {
            log.warn("解析竞品风格摘要失败，使用原始数据: {}", e.getMessage());
            return imageStyleSummary;
        }
    }
}
