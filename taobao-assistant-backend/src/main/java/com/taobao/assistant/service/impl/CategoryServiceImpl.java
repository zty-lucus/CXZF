package com.taobao.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taobao.assistant.entity.Category;
import com.taobao.assistant.mapper.CategoryMapper;
import com.taobao.assistant.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.taobao.assistant.common.exception.BusinessException;
import com.taobao.assistant.common.result.ResultCode;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    public List<Map<String, Object>> getCategoryTree(Long userId) {
        List<Category> all = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getStatus, 1)
                        .orderByAsc(Category::getSortOrder)
        );
        return buildTree(all, 0L);
    }

    @Override
    public Category createCategory(Long userId, String name, Long parentId, Integer sortOrder) {
        Category category = new Category();
        category.setName(name);
        category.setParentId(parentId != null ? parentId : 0L);
        category.setSortOrder(sortOrder != null ? sortOrder : 0);
        category.setStatus(1);

        // 计算层级
        if (category.getParentId() == 0) {
            category.setLevel(1);
        } else {
            Category parent = categoryMapper.selectById(category.getParentId());
            if (parent == null) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "父分类不存在");
            }
            category.setLevel(parent.getLevel() + 1);
        }

        categoryMapper.insert(category);
        return category;
    }

    @Override
    public void updateCategory(Long userId, Long categoryId, String name, Integer sortOrder) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) return;
        if (name != null) category.setName(name);
        if (sortOrder != null) category.setSortOrder(sortOrder);
        categoryMapper.updateById(category);
    }

    @Override
    public void deleteCategory(Long userId, Long categoryId) {
        Long childCount = categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getParentId, categoryId)
        );
        if (childCount > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该分类下还有子分类，请先删除子分类");
        }
        categoryMapper.deleteById(categoryId);
    }

    private List<Map<String, Object>> buildTree(List<Category> all, Long parentId) {
        return all.stream()
                .filter(c -> c.getParentId().equals(parentId))
                .map(c -> {
                    Map<String, Object> node = new LinkedHashMap<>();
                    node.put("id", c.getId());
                    node.put("name", c.getName());
                    node.put("level", c.getLevel());
                    node.put("sortOrder", c.getSortOrder());
                    node.put("children", buildTree(all, c.getId()));
                    return node;
                })
                .collect(Collectors.toList());
    }
}
