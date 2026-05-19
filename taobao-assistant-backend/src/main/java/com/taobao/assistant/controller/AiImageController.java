package com.taobao.assistant.controller;

import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.common.result.Result;
import com.taobao.assistant.dto.request.AiImageSelectRequest;
import com.taobao.assistant.dto.request.AiImageUploadRequest;
import com.taobao.assistant.dto.request.PageRequest;
import com.taobao.assistant.dto.response.AiImageTaskResponse;
import com.taobao.assistant.interceptor.JwtAuthInterceptor;
import com.taobao.assistant.service.AiImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "AI改图", description = "AI商品图片增强功能")
@RestController
@RequestMapping("/api/v1/ai-image")
@RequiredArgsConstructor
public class AiImageController {

    private final AiImageService aiImageService;

    @Operation(summary = "上传图片并创建改图任务")
    @PostMapping("/upload")
    public Result<AiImageTaskResponse> upload(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "productId", required = false) Long productId,
            @RequestParam(value = "analysisId", required = false) Long analysisId,
            @RequestParam(value = "targetStyle", defaultValue = "white_bg") String targetStyle,
            @RequestParam(value = "customPrompt", required = false) String customPrompt) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        AiImageUploadRequest req = new AiImageUploadRequest();
        req.setProductId(productId);
        req.setAnalysisId(analysisId);
        req.setTargetStyle(targetStyle);
        req.setCustomPrompt(customPrompt);
        return Result.success(aiImageService.uploadAndCreateTask(userId, file, req));
    }

    @Operation(summary = "查询改图任务结果")
    @GetMapping("/task/{taskId}")
    public Result<AiImageTaskResponse> getTask(
            HttpServletRequest request,
            @PathVariable Long taskId) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        return Result.success(aiImageService.getTask(userId, taskId));
    }

    @Operation(summary = "改图任务列表")
    @GetMapping("/tasks")
    public Result<PageResult<AiImageTaskResponse>> listTasks(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPage(page);
        pageRequest.setSize(size);
        return Result.success(aiImageService.listTasks(userId, pageRequest));
    }

    @Operation(summary = "选择改图结果并应用到商品")
    @PostMapping("/select")
    public Result<Void> selectResults(
            HttpServletRequest request,
            @Valid @RequestBody AiImageSelectRequest selectRequest) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        aiImageService.selectResults(userId, selectRequest);
        return Result.success();
    }

    @Operation(summary = "删除改图任务")
    @DeleteMapping("/task/{taskId}")
    public Result<Void> deleteTask(HttpServletRequest request, @PathVariable Long taskId) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        aiImageService.deleteTask(userId, taskId);
        return Result.success();
    }
}
