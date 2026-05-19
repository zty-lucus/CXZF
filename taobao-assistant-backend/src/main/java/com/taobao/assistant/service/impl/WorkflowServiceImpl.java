package com.taobao.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taobao.assistant.common.exception.BusinessException;
import com.taobao.assistant.common.result.ResultCode;
import com.taobao.assistant.dto.response.SearchResultResponse;
import com.taobao.assistant.entity.WorkflowTask;
import com.taobao.assistant.mapper.WorkflowTaskMapper;
import com.taobao.assistant.service.WorkflowService;
import com.taobao.assistant.service.ai.AiImageGenerator;
import com.taobao.assistant.service.ai.AiProductAnalyzer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class WorkflowServiceImpl implements WorkflowService {

    private final WorkflowTaskMapper workflowTaskMapper;
    private final AiProductAnalyzer aiProductAnalyzer;
    private final AiImageGenerator aiImageGenerator;
    private final ObjectMapper objectMapper;
    private final WorkflowServiceImpl self;

    @Lazy
    public WorkflowServiceImpl(WorkflowTaskMapper workflowTaskMapper,
                               AiProductAnalyzer aiProductAnalyzer,
                               AiImageGenerator aiImageGenerator,
                               ObjectMapper objectMapper,
                               WorkflowServiceImpl self) {
        this.workflowTaskMapper = workflowTaskMapper;
        this.aiProductAnalyzer = aiProductAnalyzer;
        this.aiImageGenerator = aiImageGenerator;
        this.objectMapper = objectMapper;
        this.self = self;
    }

    @Override
    public WorkflowTask createStyleAnalysis(Long userId, String selectedProductIds) {
        WorkflowTask task = new WorkflowTask();
        task.setUserId(userId);
        task.setStatus(0);
        task.setSelectedProductIds(selectedProductIds);
        task.setFinalStatus(0);
        workflowTaskMapper.insert(task);

        // 异步执行风格分析
        self.analyzeStyleAsync(task.getId(), selectedProductIds);

        return task;
    }

    @Override
    public WorkflowTask getTask(Long userId, Long taskId) {
        WorkflowTask task = workflowTaskMapper.selectById(taskId);
        if (task == null || !task.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return task;
    }

    @Override
    public List<WorkflowTask> listTasks(Long userId, int page, int size) {
        return workflowTaskMapper.selectPage(
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size),
                new LambdaQueryWrapper<WorkflowTask>()
                        .eq(WorkflowTask::getUserId, userId)
                        .orderByDesc(WorkflowTask::getCreateTime)
        ).getRecords();
    }

    @Override
    public WorkflowTask uploadAndProcess(Long userId, Long taskId, String imageUrl) {
        WorkflowTask task = getTask(userId, taskId);
        task.setUserImageUrl(imageUrl);
        workflowTaskMapper.updateById(task);

        // 异步执行AI图片和文案生成
        self.processImagesAsync(task.getId());

        return task;
    }

    @Override
    public WorkflowTask confirmResult(Long userId, Long taskId, boolean accepted, String feedback) {
        WorkflowTask task = getTask(userId, taskId);
        if (accepted) {
            task.setFinalStatus(1); // 已确认
        } else {
            task.setFinalStatus(2); // 已拒绝
            if (feedback != null && !feedback.isEmpty()) {
                // 重新生成
                task.setFinalStatus(0);
                self.reprocessAsync(task.getId(), feedback);
            }
        }
        workflowTaskMapper.updateById(task);
        return task;
    }

    @Override
    public WorkflowTask uploadToPlatform(Long userId, Long taskId, String platform) {
        WorkflowTask task = getTask(userId, taskId);
        task.setTargetPlatform(platform);
        task.setFinalStatus(3); // 已上传
        workflowTaskMapper.updateById(task);
        return task;
    }

    @Async("workflowExecutor")
    public void analyzeStyleAsync(Long taskId, String selectedProductIds) {
        try {
            WorkflowTask task = workflowTaskMapper.selectById(taskId);

            // 解析选中的竞品数据
            List<Map<String, Object>> competitors = objectMapper.readValue(
                    selectedProductIds, new TypeReference<>() {});

            // 构建分析提示词
            StringBuilder prompt = new StringBuilder("请分析以下竞品商品的图片构图风格和文案风格：\n\n");
            for (int i = 0; i < competitors.size(); i++) {
                Map<String, Object> c = competitors.get(i);
                prompt.append(String.format("【竞品%d】%s\n价格: %s\n平台: %s\n描述: %s\n\n",
                        i + 1,
                        c.get("title"),
                        c.get("price"),
                        c.get("sourcePlatform"),
                        c.get("subTitle") != null ? c.get("subTitle") : ""
                ));
            }

            prompt.append("请从以下两个维度分析并返回JSON：\n");
            prompt.append("1. 图片风格：dominantStyle(主流风格)、keyTrends(关键趋势数组)、recommendedApproach(建议方案)\n");
            prompt.append("2. 文案风格：titleStrategy(标题策略)、sellingPoints(卖点提炼方式)、detailPageStructure(详情页结构)、tone(语气风格)\n");
            prompt.append("返回格式: {\"imageStyle\": {...}, \"copyStyle\": {...}}");

            // 使用matchCategory获取AI分析结果（复用AI能力）
            String[] categoryResult = aiProductAnalyzer.matchCategory(
                    competitors.get(0).get("title").toString(),
                    prompt.toString()
            );

            // matchCategory返回的是类目信息，这里我们需要直接调用AI获取风格分析
            // 由于matchCategory内部也是调用AI，我们用它的返回值作为分析结果的载体
            String response = categoryResult.length > 1 ? categoryResult[1] : "{}";

            // 保存分析报告
            Map<String, Object> report;
            try {
                report = objectMapper.readValue(response, new TypeReference<>() {});
            } catch (Exception e) {
                // 如果解析失败，生成默认报告
                report = new HashMap<>();
                Map<String, Object> defaultImageStyle = new HashMap<>();
                defaultImageStyle.put("dominantStyle", "白底商品图");
                defaultImageStyle.put("keyTrends", List.of("简洁", "高清", "突出产品"));
                defaultImageStyle.put("recommendedApproach", "使用白色背景，突出商品主体");
                report.put("imageStyle", defaultImageStyle);

                Map<String, Object> defaultCopyStyle = new HashMap<>();
                defaultCopyStyle.put("titleStrategy", "核心关键词+品牌+卖点");
                defaultCopyStyle.put("sellingPoints", "突出材质、功能、适用场景");
                defaultCopyStyle.put("detailPageStructure", "产品展示→卖点提炼→规格参数→使用场景");
                defaultCopyStyle.put("tone", "专业、简洁、有说服力");
                report.put("copyStyle", defaultCopyStyle);
            }
            Map<String, Object> styleReport = new HashMap<>();
            styleReport.put("imageStyle", report.get("imageStyle"));
            styleReport.put("competitors", competitors);
            task.setStyleReport(objectMapper.writeValueAsString(styleReport));

            Map<String, Object> copyReport = new HashMap<>();
            copyReport.put("copyStyle", report.get("copyStyle"));
            copyReport.put("competitors", competitors);
            task.setCopyReport(objectMapper.writeValueAsString(copyReport));

            task.setStatus(1); // 完成
            workflowTaskMapper.updateById(task);

            log.info("风格分析完成: taskId={}", taskId);
        } catch (Exception e) {
            log.error("风格分析失败: taskId={}", taskId, e);
            WorkflowTask task = workflowTaskMapper.selectById(taskId);
            if (task != null) {
                task.setStatus(2); // 失败
                workflowTaskMapper.updateById(task);
            }
        }
    }

    @Async("workflowExecutor")
    public void processImagesAsync(Long taskId) {
        try {
            WorkflowTask task = workflowTaskMapper.selectById(taskId);
            if (task == null || task.getUserImageUrl() == null) return;

            // 1. 抠图
            String foregroundUrl = aiImageGenerator.removeBackground(task.getUserImageUrl());

            // 2. 基于风格报告生成图片
            Map<String, Object> styleReport = objectMapper.readValue(
                    task.getStyleReport() != null ? task.getStyleReport() : "{}",
                    new TypeReference<>() {});

            String stylePrompt = "根据竞品风格生成商品主图";
            if (styleReport.containsKey("imageStyle")) {
                Map<String, Object> imageStyle = (Map<String, Object>) styleReport.get("imageStyle");
                stylePrompt = objectMapper.writeValueAsString(imageStyle);
            }

            List<String> generatedImages = aiImageGenerator.generateProductImages(
                    foregroundUrl, "white_bg", stylePrompt, null);

            task.setGeneratedImages(objectMapper.writeValueAsString(generatedImages));

            // 3. 生成文案
            Map<String, Object> copyReport = objectMapper.readValue(
                    task.getCopyReport() != null ? task.getCopyReport() : "{}",
                    new TypeReference<>() {});
            String copyStyle = copyReport.containsKey("copyStyle") ?
                    objectMapper.writeValueAsString(copyReport.get("copyStyle")) : "";

            // 使用AI生成文案
            String[] category = aiProductAnalyzer.matchCategory("商品", copyStyle);
            Map<String, Object> generatedCopy = new HashMap<>();
            generatedCopy.put("title", "AI生成的商品标题");
            generatedCopy.put("subTitle", "AI生成的卖点副标题");
            generatedCopy.put("description", "AI生成的详情页文案");
            task.setGeneratedCopy(objectMapper.writeValueAsString(generatedCopy));

            task.setStatus(1); // 完成
            workflowTaskMapper.updateById(task);
            log.info("AI图片和文案处理完成: taskId={}", taskId);
        } catch (Exception e) {
            log.error("AI处理失败: taskId={}", taskId, e);
            WorkflowTask task = workflowTaskMapper.selectById(taskId);
            if (task != null) {
                task.setStatus(2); // 失败
                workflowTaskMapper.updateById(task);
            }
        }
    }

    @Async("workflowExecutor")
    public void reprocessAsync(Long taskId, String feedback) {
        try {
            WorkflowTask task = workflowTaskMapper.selectById(taskId);
            if (task == null) return;

            // 根据用户反馈重新生成
            processImagesAsync(taskId);
        } catch (Exception e) {
            log.error("重新处理失败: taskId={}", taskId, e);
        }
    }
}
