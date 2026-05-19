package com.taobao.assistant.service;

import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.entity.SearchHistory;

public interface SearchHistoryService {

    void recordSearch(Long userId, String keyword, int resultCount, int searchType, String sourceUrl);

    PageResult<SearchHistory> getHistory(Long userId, int page, int size);

    void deleteHistory(Long userId, Long id);
}
