package com.taobao.assistant.controller;

import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.common.result.Result;
import com.taobao.assistant.dto.request.CollectResultRequest;
import com.taobao.assistant.dto.request.ProductSearchRequest;
import com.taobao.assistant.dto.request.ProductSaveRequest;
import com.taobao.assistant.dto.request.UrlCollectRequest;
import com.taobao.assistant.dto.response.ProductResponse;
import com.taobao.assistant.dto.response.SearchResultResponse;
import com.taobao.assistant.entity.SearchHistory;
import com.taobao.assistant.interceptor.JwtAuthInterceptor;
import com.taobao.assistant.service.ProductService;
import com.taobao.assistant.service.SearchHistoryService;
import com.taobao.assistant.service.ai.AiProductAnalyzer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Tag(name = "商品搜索", description = "AI智能搜索与URL采集")
@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final AiProductAnalyzer aiProductAnalyzer;
    private final SearchHistoryService searchHistoryService;
    private final ProductService productService;

    // 搜索结果临时缓存（searchId -> CacheEntry），限制最大1000条
    private static final int MAX_CACHE_SIZE = 1000;
    private record CacheEntry(Long userId, SearchResultResponse result) {}
    private final Map<String, CacheEntry> searchResultCache = new ConcurrentHashMap<>();

    @Operation(summary = "AI智能搜索", description = "输入关键词，AI分析返回结构化商品数据")
    @PostMapping("/ai")
    public Result<List<SearchResultResponse>> aiSearch(HttpServletRequest request,
                                                       @Valid @RequestBody ProductSearchRequest searchRequest) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);

        List<SearchResultResponse> results = aiProductAnalyzer.searchProducts(
                searchRequest.getKeyword(),
                searchRequest.getPlatform(),
                searchRequest.getLimit()
        );

        // 缓存搜索结果（超出限制时淘汰最早的一半）
        if (searchResultCache.size() > MAX_CACHE_SIZE) {
            Iterator<String> it = searchResultCache.keySet().iterator();
            int toRemove = MAX_CACHE_SIZE / 2;
            while (it.hasNext() && toRemove-- > 0) {
                it.next();
                it.remove();
            }
        }
        for (SearchResultResponse r : results) {
            searchResultCache.put(r.getSearchId(), new CacheEntry(userId, r));
        }

        // 记录搜索历史
        searchHistoryService.recordSearch(userId, searchRequest.getKeyword(), results.size(), 1, null);

        return Result.success(results);
    }

    @Operation(summary = "URL采集", description = "通过商品链接，AI提取商品信息")
    @PostMapping("/url")
    public Result<SearchResultResponse> urlCollect(HttpServletRequest request,
                                                   @Valid @RequestBody UrlCollectRequest urlRequest) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);

        SearchResultResponse result = aiProductAnalyzer.analyzeUrl(urlRequest.getUrl());
        searchResultCache.put(result.getSearchId(), new CacheEntry(userId, result));

        // 记录搜索历史
        searchHistoryService.recordSearch(userId, urlRequest.getUrl(), 1, 2, urlRequest.getUrl());

        return Result.success(result);
    }

    @Operation(summary = "收藏到商品库", description = "将搜索结果转为商品记录保存")
    @PostMapping("/collect")
    public Result<ProductResponse> collectToProduct(HttpServletRequest request,
                                                    @Valid @RequestBody CollectResultRequest collectRequest) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);

        CacheEntry cacheEntry = searchResultCache.get(collectRequest.getSearchResultId());
        if (cacheEntry == null) {
            return Result.error(404, "搜索结果已过期，请重新搜索");
        }
        if (!cacheEntry.userId().equals(userId)) {
            return Result.error(403, "无权访问此搜索结果");
        }
        SearchResultResponse searchResult = cacheEntry.result();

        // 转为商品保存请求
        ProductSaveRequest saveRequest = new ProductSaveRequest();
        saveRequest.setTitle(searchResult.getTitle());
        saveRequest.setSubTitle(searchResult.getSubTitle());
        saveRequest.setPrice(searchResult.getPrice() != null ? searchResult.getPrice() : BigDecimal.ZERO);
        saveRequest.setOriginalPrice(searchResult.getOriginalPrice());
        saveRequest.setDescription(searchResult.getDescription());
        saveRequest.setCategoryId(collectRequest.getCategoryId());
        saveRequest.setSourceUrl(searchResult.getSourceUrl());
        saveRequest.setSourcePlatform(searchResult.getSourcePlatform());
        saveRequest.setProps(searchResult.getProps());

        ProductResponse product = productService.createProduct(userId, saveRequest);

        // 从缓存移除
        searchResultCache.remove(collectRequest.getSearchResultId());

        return Result.success(product);
    }

    @GetMapping("/history")
    public Result<PageResult<SearchHistory>> history(HttpServletRequest request,
                                                     @RequestParam(defaultValue = "1") int page,
                                                     @RequestParam(defaultValue = "20") int size) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        return Result.success(searchHistoryService.getHistory(userId, page, size));
    }

    @DeleteMapping("/history/{id}")
    public Result<Void> deleteHistory(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        searchHistoryService.deleteHistory(userId, id);
        return Result.success();
    }
}
