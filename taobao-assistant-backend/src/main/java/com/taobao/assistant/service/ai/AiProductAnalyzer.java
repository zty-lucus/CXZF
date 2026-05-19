package com.taobao.assistant.service.ai;

import com.taobao.assistant.dto.response.SearchResultResponse;

import java.util.List;

public interface AiProductAnalyzer {

    /**
     * AI 智能搜索商品
     * @param keyword 搜索关键词
     * @param platform 指定平台（可选）
     * @param limit 返回数量
     * @return 商品搜索结果列表
     */
    List<SearchResultResponse> searchProducts(String keyword, String platform, int limit);

    /**
     * AI 分析商品链接提取信息
     * @param url 商品链接
     * @return 商品信息
     */
    SearchResultResponse analyzeUrl(String url);

    /**
     * AI 匹配淘宝类目
     * @param title 商品标题
     * @param description 商品描述
     * @return 类目信息 [catId, catName]
     */
    String[] matchCategory(String title, String description);
}
