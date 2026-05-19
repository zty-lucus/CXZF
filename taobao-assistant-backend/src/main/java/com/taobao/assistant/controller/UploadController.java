package com.taobao.assistant.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taobao.assistant.common.exception.BusinessException;
import com.taobao.assistant.common.result.Result;
import com.taobao.assistant.common.result.ResultCode;
import com.taobao.assistant.entity.Product;
import com.taobao.assistant.entity.TaobaoAuth;
import com.taobao.assistant.entity.ProductImage;
import com.taobao.assistant.interceptor.JwtAuthInterceptor;
import com.taobao.assistant.mapper.ProductImageMapper;
import com.taobao.assistant.mapper.ProductMapper;
import com.taobao.assistant.service.UploadHistoryService;
import com.taobao.assistant.service.taobao.TaobaoAuthService;
import com.taobao.assistant.service.taobao.TaobaoImageService;
import com.taobao.assistant.service.taobao.TaobaoItemService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/upload")
@RequiredArgsConstructor
public class UploadController {

    private final TaobaoAuthService taobaoAuthService;
    private final TaobaoImageService taobaoImageService;
    private final TaobaoItemService taobaoItemService;
    private final UploadHistoryService uploadHistoryService;
    private final ProductMapper productMapper;
    private final ProductImageMapper productImageMapper;
    private final ObjectMapper objectMapper;

    @PostMapping("/single")
    public Result<Map<String, Object>> uploadSingle(HttpServletRequest request,
                                                     @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        if (body.get("productId") == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "缺少productId参数");
        }
        Long productId = Long.valueOf(body.get("productId").toString());
        String platform = body.get("platform") != null ? body.get("platform").toString() : "taobao";

        // 检查授权
        TaobaoAuth auth = taobaoAuthService.getAuth(userId, platform);
        if (auth == null || auth.getTokenExpire().isBefore(java.time.LocalDateTime.now())) {
            throw new BusinessException(ResultCode.TAOBAO_AUTH_EXPIRED);
        }

        Product product = productMapper.selectById(productId);
        if (product == null || !product.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }

        // 更新状态为上传中
        product.setStatus(2);
        productMapper.updateById(product);

        try {
            // Step 1: 上传主图到图片空间
            List<ProductImage> mainImages = productImageMapper.selectList(
                    new LambdaQueryWrapper<ProductImage>()
                            .eq(ProductImage::getProductId, productId)
                            .eq(ProductImage::getImageType, 1)
                            .orderByAsc(ProductImage::getSortOrder)
            );

            List<String> imageUrls = new ArrayList<>();
            for (ProductImage img : mainImages) {
                String url = taobaoImageService.uploadImage(auth.getAccessToken(), img.getStoredUrl(), platform);
                if ("tmall".equals(platform)) {
                    img.setTmallUrl(url);
                } else {
                    img.setTaobaoUrl(url);
                }
                productImageMapper.updateById(img);
                imageUrls.add(url);
            }

            // Step 2: 发布商品
            Long numIid = taobaoItemService.publishItem(auth.getAccessToken(), product, platform);

            // Step 3: 更新商品状态
            product.setStatus(3);
            productMapper.updateById(product);

            // Step 4: 记录上传历史
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("numIid", numIid);
            responseData.put("platform", platform);
            responseData.put("imageCount", imageUrls.size());

            uploadHistoryService.recordUpload(userId, productId, numIid, 1, null,
                    "{}", objectMapper.writeValueAsString(responseData));

            Map<String, Object> result = new HashMap<>();
            result.put("numIid", numIid);
            result.put("platform", platform);
            result.put("message", "上传到" + ("tmall".equals(platform) ? "天猫" : "淘宝") + "成功");
            return Result.success(result);

        } catch (Exception e) {
            log.error("上传商品到{}失败: productId={}", platform, productId, e);

            product.setStatus(4);
            productMapper.updateById(product);

            uploadHistoryService.recordUpload(userId, productId, null, 2, e.getMessage(), "{}", "{}");

            throw new BusinessException(ResultCode.TAOBAO_UPLOAD_FAILED.getCode(), "上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/batch")
    public Result<List<Map<String, Object>>> uploadBatch(HttpServletRequest request,
                                                         @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        if (body.get("productIds") == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "缺少productIds参数");
        }
        List<Long> productIds = ((List<?>) body.get("productIds")).stream()
                .map(id -> Long.valueOf(id.toString()))
                .toList();
        String platform = body.get("platform") != null ? body.get("platform").toString() : "taobao";
        List<Map<String, Object>> results = new ArrayList<>();

        for (Long productId : productIds) {
            try {
                Map<String, Object> param = new HashMap<>();
                param.put("productId", productId);
                param.put("platform", platform);
                var result = uploadSingle(request, param);
                results.add(result.getData());
            } catch (Exception e) {
                Map<String, Object> failResult = new HashMap<>();
                failResult.put("productId", productId);
                failResult.put("error", e.getMessage());
                results.add(failResult);
            }
        }

        return Result.success(results);
    }
}
