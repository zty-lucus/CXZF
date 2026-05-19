package com.taobao.assistant.controller;

import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.common.result.Result;
import com.taobao.assistant.dto.request.CompetitorAnalysisRequest;
import com.taobao.assistant.dto.request.PageRequest;
import com.taobao.assistant.dto.response.CompetitorAnalysisResponse;
import com.taobao.assistant.interceptor.JwtAuthInterceptor;
import com.taobao.assistant.service.CompetitorAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "竞品分析", description = "AI竞品分析功能")
@RestController
@RequestMapping("/api/v1/competitor")
@RequiredArgsConstructor
public class CompetitorAnalysisController {

    private final CompetitorAnalysisService competitorAnalysisService;

    @Operation(summary = "创建竞品分析")
    @PostMapping("/analyze")
    public Result<CompetitorAnalysisResponse> analyze(
            HttpServletRequest request,
            @Valid @RequestBody CompetitorAnalysisRequest analysisRequest) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        return Result.success(competitorAnalysisService.createAnalysis(userId, analysisRequest));
    }

    @Operation(summary = "查询分析结果")
    @GetMapping("/{id}")
    public Result<CompetitorAnalysisResponse> getAnalysis(
            HttpServletRequest request,
            @PathVariable Long id) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        return Result.success(competitorAnalysisService.getAnalysis(userId, id));
    }

    @Operation(summary = "分析列表")
    @GetMapping
    public Result<PageResult<CompetitorAnalysisResponse>> list(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPage(page);
        pageRequest.setSize(size);
        return Result.success(competitorAnalysisService.listAnalyses(userId, pageRequest));
    }

    @Operation(summary = "删除分析记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        competitorAnalysisService.deleteAnalysis(userId, id);
        return Result.success();
    }
}
