package com.taobao.assistant.controller;

import com.taobao.assistant.common.result.PageResult;
import com.taobao.assistant.common.result.Result;
import com.taobao.assistant.dto.request.PageRequest;
import com.taobao.assistant.dto.request.ProductSaveRequest;
import com.taobao.assistant.dto.response.DashboardResponse;
import com.taobao.assistant.dto.response.ProductDetailResponse;
import com.taobao.assistant.dto.response.ProductResponse;
import com.taobao.assistant.interceptor.JwtAuthInterceptor;
import com.taobao.assistant.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "商品管理", description = "商品CRUD操作")
@RestController
@RequestMapping("/api/v1/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "商品列表", description = "分页查询商品列表，支持按关键词、状态、分类筛选")
    @GetMapping
    public Result<PageResult<ProductResponse>> list(HttpServletRequest request, PageRequest pageRequest) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        return Result.success(productService.listProducts(userId, pageRequest));
    }

    @Operation(summary = "商品详情")
    @GetMapping("/{id}")
    public Result<ProductDetailResponse> detail(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        return Result.success(productService.getProductDetail(userId, id));
    }

    @Operation(summary = "新增商品")
    @PostMapping
    public Result<ProductResponse> create(HttpServletRequest request, @Valid @RequestBody ProductSaveRequest saveRequest) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        return Result.success(productService.createProduct(userId, saveRequest));
    }

    @Operation(summary = "更新商品")
    @PutMapping("/{id}")
    public Result<Void> update(HttpServletRequest request, @PathVariable Long id, @Valid @RequestBody ProductSaveRequest saveRequest) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        productService.updateProduct(userId, id, saveRequest);
        return Result.success();
    }

    @Operation(summary = "删除商品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        productService.deleteProduct(userId, id);
        return Result.success();
    }

    @Operation(summary = "批量删除商品")
    @PostMapping("/batch-delete")
    public Result<Void> batchDelete(HttpServletRequest request, @RequestBody Map<String, List<Long>> body) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        productService.batchDeleteProducts(userId, body.get("ids"));
        return Result.success();
    }

    @Operation(summary = "更新商品状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        productService.updateStatus(userId, id, body.get("status"));
        return Result.success();
    }

    @Operation(summary = "商品统计", description = "获取各状态商品数量和最近商品列表")
    @GetMapping("/stats")
    public Result<DashboardResponse> stats(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        return Result.success(productService.getDashboardStats(userId));
    }
}
