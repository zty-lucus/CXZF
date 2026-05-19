package com.taobao.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.entity.SearchHistory;
import com.taobao.assistant.mapper.SearchHistoryMapper;
import com.taobao.assistant.service.SearchHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SearchHistoryServiceImpl implements SearchHistoryService {

    private final SearchHistoryMapper searchHistoryMapper;

    @Override
    public void recordSearch(Long userId, String keyword, int resultCount, int searchType, String sourceUrl) {
        SearchHistory history = new SearchHistory();
        history.setUserId(userId);
        history.setKeyword(keyword);
        history.setResultCount(resultCount);
        history.setSearchType(searchType);
        history.setSourceUrl(sourceUrl);
        searchHistoryMapper.insert(history);
    }

    @Override
    public PageResult<SearchHistory> getHistory(Long userId, int page, int size) {
        Page<SearchHistory> p = new Page<>(page, size);
        LambdaQueryWrapper<SearchHistory> wrapper = new LambdaQueryWrapper<SearchHistory>()
                .eq(SearchHistory::getUserId, userId)
                .orderByDesc(SearchHistory::getCreateTime);
        Page<SearchHistory> result = searchHistoryMapper.selectPage(p, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
    }

    @Override
    public void deleteHistory(Long userId, Long id) {
        SearchHistory history = searchHistoryMapper.selectById(id);
        if (history != null && history.getUserId().equals(userId)) {
            searchHistoryMapper.deleteById(id);
        }
    }
}
