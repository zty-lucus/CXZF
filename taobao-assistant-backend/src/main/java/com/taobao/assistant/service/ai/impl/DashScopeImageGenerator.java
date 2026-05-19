package com.taobao.assistant.service.ai.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taobao.assistant.common.exception.BusinessException;
import com.taobao.assistant.common.result.ResultCode;
import com.taobao.assistant.service.ai.AiImageGenerator;
import com.taobao.assistant.service.storage.FileStorageService;
import com.taobao.assistant.util.HttpClientUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashScopeImageGenerator implements AiImageGenerator {

    @Value("${app.ai.dashscope-url:https://dashscope.aliyuncs.com/api/v1}")
    private String dashscopeApiBase;

    @Value("${app.image.bg-removal-model:wanx-background-removal-v1}")
    private String bgRemovalModel;

    @Value("${app.image.generation-model:wanx2.1-t2i-turbo}")
    private String imageGenModel;

    @Value("${app.ai.dashscope-api-key:${app.ai.api-key}}")
    private String apiKey;

    @Value("${app.image.images-per-style:2}")
    private int imagesPerStyle;

    @Value("${app.image.image-width:800}")
    private int imageWidth;

    @Value("${app.image.image-height:800}")
    private int imageHeight;

    private final FileStorageService fileStorageService;
    private final ObjectMapper objectMapper;

    @Override
    public String removeBackground(String imageUrl) {
        try {
            // 提交抠图任务
            String submitUrl = dashscopeApiBase + "/services/aigc/image2image/image-synthesis";

            Map<String, Object> body = new HashMap<>();
            body.put("model", bgRemovalModel);

            Map<String, Object> input = new HashMap<>();
            input.put("image_url", imageUrl);
            body.put("input", input);

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("n", 1);
            body.put("parameters", parameters);

            String bodyJson = objectMapper.writeValueAsString(body);
            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "Bearer " + apiKey);
            headers.put("Content-Type", "application/json");
            headers.put("X-DashScope-Async", "enable");

            String submitResponse = HttpClientUtil.postJson(submitUrl, bodyJson, headers);
            JsonNode submitRoot = objectMapper.readTree(submitResponse);
            String taskId = submitRoot.path("output").path("task_id").asText();

            if (taskId == null || taskId.isEmpty()) {
                throw new BusinessException(ResultCode.AI_IMAGE_BG_REMOVAL_FAILED);
            }

            // 轮询任务结果
            String resultUrl = pollTaskResult(taskId);

            // 下载到本地存储
            return fileStorageService.downloadAndStore(resultUrl, "ai-image/removed-bg");

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("AI抠图失败: {}", imageUrl, e);
            throw new BusinessException(ResultCode.AI_IMAGE_BG_REMOVAL_FAILED);
        }
    }

    @Override
    public List<String> generateProductImages(String foregroundImageUrl, String styleType,
                                               String stylePrompt, String referenceImageUrl) {
        try {
            List<String> results = new ArrayList<>();

            // 构建生成提示词
            String prompt = buildPrompt(styleType, stylePrompt);

            // 提交图片生成任务
            String submitUrl = dashscopeApiBase + "/services/aigc/text2image/image-synthesis";

            Map<String, Object> body = new HashMap<>();
            body.put("model", imageGenModel);

            Map<String, Object> input = new HashMap<>();
            input.put("prompt", prompt);
            body.put("input", input);

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("n", imagesPerStyle);
            parameters.put("size", imageWidth + "*" + imageHeight);
            body.put("parameters", parameters);

            String bodyJson = objectMapper.writeValueAsString(body);
            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "Bearer " + apiKey);
            headers.put("Content-Type", "application/json");
            headers.put("X-DashScope-Async", "enable");

            String submitResponse = HttpClientUtil.postJson(submitUrl, bodyJson, headers);
            JsonNode submitRoot = objectMapper.readTree(submitResponse);
            String taskId = submitRoot.path("output").path("task_id").asText();

            if (taskId == null || taskId.isEmpty()) {
                throw new BusinessException(ResultCode.AI_IMAGE_GENERATION_FAILED);
            }

            // 轮询任务结果
            List<String> resultImageUrls = pollTaskResults(taskId);

            // 下载到本地存储
            for (String url : resultImageUrls) {
                String localUrl = fileStorageService.downloadAndStore(url, "ai-image/generated");
                results.add(localUrl);
            }

            return results;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("AI图片生成失败", e);
            throw new BusinessException(ResultCode.AI_IMAGE_GENERATION_FAILED);
        }
    }

    private String pollTaskResult(String taskId) throws Exception {
        List<String> urls = pollTaskResults(taskId);
        return urls.isEmpty() ? null : urls.get(0);
    }

    private List<String> pollTaskResults(String taskId) throws Exception {
        String checkUrl = dashscopeApiBase + "/tasks/" + taskId;
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + apiKey);

        int maxRetries = 60;
        for (int i = 0; i < maxRetries; i++) {
            Thread.sleep(3000);

            String response = HttpClientUtil.get(checkUrl, headers);
            JsonNode root = objectMapper.readTree(response);
            String status = root.path("output").path("task_status").asText();

            if ("SUCCEEDED".equals(status)) {
                JsonNode results = root.path("output").path("results");
                if (results != null && results.isArray() && !results.isEmpty()) {
                    List<String> urls = new ArrayList<>();
                    for (JsonNode r : results) {
                        String url = r.path("url").asText();
                        if (url != null && !url.isEmpty()) {
                            urls.add(url);
                        }
                    }
                    if (!urls.isEmpty()) return urls;
                }
                // 对于抠图任务，结果可能在不同字段
                String resultUrl = root.path("output").path("result_url").asText();
                if (resultUrl != null && !resultUrl.isEmpty()) {
                    return List.of(resultUrl);
                }
                throw new BusinessException(ResultCode.AI_IMAGE_GENERATION_FAILED);
            } else if ("FAILED".equals(status)) {
                String message = root.path("output").path("message").asText();
                log.error("DashScope任务失败: {}", message);
                throw new BusinessException(ResultCode.AI_IMAGE_GENERATION_FAILED);
            }
            // PENDING 或 RUNNING，继续等待
        }

        throw new BusinessException(ResultCode.AI_IMAGE_GENERATION_FAILED);
    }

    private String buildPrompt(String styleType, String customPrompt) {
        if ("custom".equals(styleType) && customPrompt != null && !customPrompt.isEmpty()) {
            return customPrompt;
        }

        return switch (styleType) {
            case "white_bg" -> "Professional product photography, product on pure white background, " +
                    "studio lighting, clean composition, high resolution, e-commerce style";
            case "lifestyle" -> "Product in lifestyle setting, cozy home environment, " +
                    "natural lighting, warm atmosphere, professional product photography";
            case "gradient" -> "Product on soft gradient background, professional e-commerce photography, " +
                    "studio lighting, modern minimalist style";
            default -> "Professional product photography, clean background, studio lighting";
        };
    }
}
