package com.taobao.assistant.service;

import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.dto.request.PageRequest;
import com.taobao.assistant.dto.request.ProductSaveRequest;
import com.taobao.assistant.dto.response.DashboardResponse;
import com.taobao.assistant.dto.response.ProductDetailResponse;
import com.taobao.assistant.dto.response.ProductResponse;
import com.taobao.assistant.entity.Product;

import java.util.List;

public interface ProductService {

    PageResult<ProductResponse> listProducts(Long userId, PageRequest request);

    ProductDetailResponse getProductDetail(Long userId, Long productId);

    ProductResponse createProduct(Long userId, ProductSaveRequest request);

    void updateProduct(Long userId, Long productId, ProductSaveRequest request);

    void deleteProduct(Long userId, Long productId);

    void batchDeleteProducts(Long userId, List<Long> ids);

    void updateStatus(Long userId, Long productId, Integer status);

    DashboardResponse getDashboardStats(Long userId);
}
