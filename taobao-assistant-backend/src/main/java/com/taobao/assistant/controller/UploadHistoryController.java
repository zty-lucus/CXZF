package com.taobao.assistant.controller;

import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.common.result.Result;
import com.taobao.assistant.entity.UploadHistory;
import com.taobao.assistant.interceptor.JwtAuthInterceptor;
import com.taobao.assistant.service.UploadHistoryService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/history")
@RequiredArgsConstructor
public class UploadHistoryController {

    private final UploadHistoryService uploadHistoryService;

    @GetMapping
    public Result<PageResult<UploadHistory>> list(HttpServletRequest request,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        return Result.success(uploadHistoryService.getHistory(userId, status, page, size));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        uploadHistoryService.deleteHistory(userId, id);
        return Result.success();
    }
}
