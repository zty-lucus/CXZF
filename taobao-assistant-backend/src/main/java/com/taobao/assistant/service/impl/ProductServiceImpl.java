package com.taobao.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taobao.assistant.common.exception.BusinessException;
import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.common.result.ResultCode;
import com.taobao.assistant.dto.request.PageRequest;
import com.taobao.assistant.dto.request.ProductSaveRequest;
import com.taobao.assistant.dto.response.DashboardResponse;
import com.taobao.assistant.dto.response.ProductDetailResponse;
import com.taobao.assistant.dto.response.ProductResponse;
import com.taobao.assistant.entity.Product;
import com.taobao.assistant.entity.ProductImage;
import com.taobao.assistant.mapper.ProductImageMapper;
import com.taobao.assistant.mapper.ProductMapper;
import com.taobao.assistant.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final ProductImageMapper productImageMapper;
    private final ObjectMapper objectMapper;

    @Override
    public PageResult<ProductResponse> listProducts(Long userId, PageRequest request) {
        Page<Product> page = new Page<>(request.getPage(), request.getSize());

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getUserId, userId)
                .like(StringUtils.hasText(request.getKeyword()), Product::getTitle, request.getKeyword())
                .eq(request.getStatus() != null, Product::getStatus, request.getStatus())
                .eq(request.getCategoryId() != null, Product::getCategoryId, request.getCategoryId())
                .orderByDesc(Product::getCreateTime);

        Page<Product> result = productMapper.selectPage(page, wrapper);

        // 批量查询当前页所有商品的主图（避免 N+1）
        List<Long> productIds = result.getRecords().stream().map(Product::getId).toList();
        Map<Long, List<String>> imageMap = new HashMap<>();
        if (!productIds.isEmpty()) {
            List<ProductImage> allImages = productImageMapper.selectList(
                    new LambdaQueryWrapper<ProductImage>()
                            .in(ProductImage::getProductId, productIds)
                            .eq(ProductImage::getImageType, 1)
                            .orderByAsc(ProductImage::getSortOrder)
            );
            for (ProductImage img : allImages) {
                imageMap.computeIfAbsent(img.getProductId(), k -> new ArrayList<>()).add(img.getStoredUrl());
            }
        }

        List<ProductResponse> list = result.getRecords().stream().map(product -> {
            ProductResponse resp = new ProductResponse();
            BeanUtils.copyProperties(product, resp);
            resp.setMainImages(imageMap.getOrDefault(product.getId(), List.of()));
            return resp;
        }).collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), list, result.getCurrent(), result.getSize());
    }

    @Override
    public ProductDetailResponse getProductDetail(Long userId, Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || !product.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }

        ProductDetailResponse resp = new ProductDetailResponse();
        BeanUtils.copyProperties(product, resp);
        resp.setSkuListJson(product.getSkuList());
        resp.setPropsJson(product.getProps());

        // 查询所有图片
        List<ProductImage> allImages = productImageMapper.selectList(
                new LambdaQueryWrapper<ProductImage>()
                        .eq(ProductImage::getProductId, productId)
                        .orderByAsc(ProductImage::getImageType)
                        .orderByAsc(ProductImage::getSortOrder)
        );

        resp.setMainImageList(allImages.stream()
                .filter(img -> img.getImageType() == 1)
                .map(this::toImageResponse)
                .collect(Collectors.toList()));

        resp.setDetailImageList(allImages.stream()
                .filter(img -> img.getImageType() == 2)
                .map(this::toImageResponse)
                .collect(Collectors.toList()));

        return resp;
    }

    @Override
    @Transactional
    public ProductResponse createProduct(Long userId, ProductSaveRequest request) {
        Product product = new Product();
        BeanUtils.copyProperties(request, product);
        product.setUserId(userId);
        product.setStatus(0); // 草稿

        if (request.getSkuList() != null) {
            try {
                product.setSkuList(objectMapper.writeValueAsString(request.getSkuList()));
            } catch (JsonProcessingException e) {
                product.setSkuList("[]");
            }
        }
        if (request.getProps() != null) {
            try {
                product.setProps(objectMapper.writeValueAsString(request.getProps()));
            } catch (JsonProcessingException e) {
                product.setProps("{}");
            }
        }

        productMapper.insert(product);

        ProductResponse resp = new ProductResponse();
        BeanUtils.copyProperties(product, resp);
        return resp;
    }

    @Override
    @Transactional
    public void updateProduct(Long userId, Long productId, ProductSaveRequest request) {
        Product product = productMapper.selectById(productId);
        if (product == null || !product.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }

        BeanUtils.copyProperties(request, product, "id", "userId", "status", "createTime", "updateTime", "deleted");

        if (request.getSkuList() != null) {
            try {
                product.setSkuList(objectMapper.writeValueAsString(request.getSkuList()));
            } catch (JsonProcessingException e) {
                product.setSkuList("[]");
                log.warn("SKU列表序列化失败，已设为空: {}", e.getMessage());
            }
        }
        if (request.getProps() != null) {
            try {
                product.setProps(objectMapper.writeValueAsString(request.getProps()));
            } catch (JsonProcessingException e) {
                product.setProps("{}");
                log.warn("属性序列化失败，已设为空: {}", e.getMessage());
            }
        }

        productMapper.updateById(product);
    }

    @Override
    @Transactional
    public void deleteProduct(Long userId, Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || !product.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        productMapper.deleteById(productId);
    }

    @Override
    @Transactional
    public void batchDeleteProducts(Long userId, List<Long> ids) {
        for (Long id : ids) {
            Product product = productMapper.selectById(id);
            if (product != null && product.getUserId().equals(userId)) {
                productMapper.deleteById(id);
            }
        }
    }

    @Override
    public void updateStatus(Long userId, Long productId, Integer status) {
        if (status == null || status < 0 || status > 4) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "无效的状态值，合法范围: 0-4");
        }
        Product product = productMapper.selectById(productId);
        if (product == null || !product.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        product.setStatus(status);
        productMapper.updateById(product);
    }

    @Override
    public DashboardResponse getDashboardStats(Long userId) {
        DashboardResponse resp = new DashboardResponse();

        List<Map<String, Object>> stats = productMapper.countByStatus(userId);
        Map<Integer, Long> statusMap = new HashMap<>();
        for (Map<String, Object> row : stats) {
            Integer status = ((Number) row.get("status")).intValue();
            Long count = ((Number) row.get("count")).longValue();
            statusMap.put(status, count);
        }

        resp.setTotalProducts(statusMap.values().stream().mapToLong(Long::longValue).sum());
        resp.setDraftCount(statusMap.getOrDefault(0, 0L));
        resp.setPendingCount(statusMap.getOrDefault(1, 0L));
        resp.setUploadedCount(statusMap.getOrDefault(3, 0L));
        resp.setFailedCount(statusMap.getOrDefault(4, 0L));

        // 最近5个商品
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getUserId, userId)
                .orderByDesc(Product::getCreateTime)
                .last("LIMIT 5");
        List<Product> recent = productMapper.selectList(wrapper);
        resp.setRecentProducts(recent.stream().map(p -> {
            ProductResponse pr = new ProductResponse();
            BeanUtils.copyProperties(p, pr);
            return pr;
        }).collect(Collectors.toList()));

        return resp;
    }

    private com.taobao.assistant.dto.response.ImageResponse toImageResponse(ProductImage img) {
        com.taobao.assistant.dto.response.ImageResponse resp = new com.taobao.assistant.dto.response.ImageResponse();
        BeanUtils.copyProperties(img, resp);
        return resp;
    }
}
