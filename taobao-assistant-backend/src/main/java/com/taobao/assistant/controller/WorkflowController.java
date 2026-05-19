package com.taobao.assistant.controller;

import com.taobao.assistant.common.result.Result;
import com.taobao.assistant.entity.WorkflowTask;
import com.taobao.assistant.interceptor.JwtAuthInterceptor;
import com.taobao.assistant.service.WorkflowService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/workflow")
@RequiredArgsConstructor
public class WorkflowController {

    private final WorkflowService workflowService;

    @PostMapping("/analyze-style")
    public Result<WorkflowTask> analyzeStyle(HttpServletRequest request,
                                              @RequestBody Map<String, String> body) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        String selectedProductIds = body.get("selectedProductIds");
        WorkflowTask task = workflowService.createStyleAnalysis(userId, selectedProductIds);
        return Result.success(task);
    }

    @GetMapping("/{taskId}")
    public Result<WorkflowTask> getTask(HttpServletRequest request,
                                         @PathVariable Long taskId) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        WorkflowTask task = workflowService.getTask(userId, taskId);
        return Result.success(task);
    }

    @GetMapping
    public Result<List<WorkflowTask>> listTasks(HttpServletRequest request,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        List<WorkflowTask> tasks = workflowService.listTasks(userId, page, size);
        return Result.success(tasks);
    }

    @PostMapping("/{taskId}/upload-image")
    public Result<WorkflowTask> uploadImage(HttpServletRequest request,
                                             @PathVariable Long taskId,
                                             @RequestBody Map<String, String> body) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        String imageUrl = body.get("imageUrl");
        WorkflowTask task = workflowService.uploadAndProcess(userId, taskId, imageUrl);
        return Result.success(task);
    }

    @PostMapping("/{taskId}/confirm")
    public Result<WorkflowTask> confirm(HttpServletRequest request,
                                         @PathVariable Long taskId,
                                         @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        boolean accepted = Boolean.TRUE.equals(body.get("accepted"));
        String feedback = (String) body.get("feedback");
        WorkflowTask task = workflowService.confirmResult(userId, taskId, accepted, feedback);
        return Result.success(task);
    }

    @PostMapping("/{taskId}/upload-to-platform")
    public Result<Map<String, Object>> uploadToPlatform(HttpServletRequest request,
                                                         @PathVariable Long taskId,
                                                         @RequestBody Map<String, String> body) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        String platform = body.get("platform");
        WorkflowTask task = workflowService.uploadToPlatform(userId, taskId, platform);

        Map<String, Object> result = new HashMap<>();
        result.put("taskId", task.getId());
        result.put("platform", platform);
        result.put("message", "上传任务已创建");
        return Result.success(result);
    }
}
