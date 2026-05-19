package com.taobao.assistant.service;

import com.taobao.assistant.entity.Category;

import java.util.List;
import java.util.Map;

public interface CategoryService {

    List<Map<String, Object>> getCategoryTree(Long userId);

    Category createCategory(Long userId, String name, Long parentId, Integer sortOrder);

    void updateCategory(Long userId, Long categoryId, String name, Integer sortOrder);

    void deleteCategory(Long userId, Long categoryId);
}
