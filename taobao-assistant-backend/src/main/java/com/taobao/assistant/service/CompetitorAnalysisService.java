package com.taobao.assistant.service;

import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.dto.request.CompetitorAnalysisRequest;
import com.taobao.assistant.dto.request.PageRequest;
import com.taobao.assistant.dto.response.CompetitorAnalysisResponse;

public interface CompetitorAnalysisService {

    CompetitorAnalysisResponse createAnalysis(Long userId, CompetitorAnalysisRequest request);

    CompetitorAnalysisResponse getAnalysis(Long userId, Long analysisId);

    PageResult<CompetitorAnalysisResponse> listAnalyses(Long userId, PageRequest request);

    void deleteAnalysis(Long userId, Long analysisId);
}
