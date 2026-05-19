package com.taobao.assistant.controller;

import com.taobao.assistant.common.result.Result;
import com.taobao.assistant.dto.response.ImageResponse;
import com.taobao.assistant.interceptor.JwtAuthInterceptor;
import com.taobao.assistant.service.ProductImageService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/product/{productId}/image")
@RequiredArgsConstructor
public class ProductImageController {

    private final ProductImageService productImageService;

    @GetMapping
    public Result<List<ImageResponse>> list(@PathVariable Long productId,
                                            @RequestParam(required = false) Integer imageType) {
        return Result.success(productImageService.getImages(productId, imageType));
    }

    @PostMapping("/upload")
    public Result<ImageResponse> upload(HttpServletRequest request,
                                        @PathVariable Long productId,
                                        @RequestParam("file") MultipartFile file,
                                        @RequestParam(defaultValue = "1") Integer imageType) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        return Result.success(productImageService.uploadImage(userId, productId, file, imageType));
    }

    @PostMapping("/download-url")
    public Result<ImageResponse> downloadUrl(HttpServletRequest request,
                                             @PathVariable Long productId,
                                             @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        String imageUrl = (String) body.get("imageUrl");
        Integer imageType = (Integer) body.getOrDefault("imageType", 1);
        return Result.success(productImageService.downloadFromUrl(userId, productId, imageUrl, imageType));
    }

    @PostMapping("/batch-download")
    public Result<List<ImageResponse>> batchDownload(HttpServletRequest request,
                                                     @PathVariable Long productId,
                                                     @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        @SuppressWarnings("unchecked")
        List<String> imageUrls = (List<String>) body.get("imageUrls");
        Integer imageType = (Integer) body.getOrDefault("imageType", 1);
        return Result.success(productImageService.batchDownload(userId, productId, imageUrls, imageType));
    }

    @DeleteMapping("/{imageId}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long imageId) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        productImageService.deleteImage(userId, imageId);
        return Result.success();
    }

    @PutMapping("/sort")
    public Result<Void> updateSort(HttpServletRequest request,
                                   @PathVariable Long productId,
                                   @RequestBody Map<String, List<Long>> body) {
        Long userId = (Long) request.getAttribute(JwtAuthInterceptor.USER_ID_ATTR);
        productImageService.updateSortOrder(userId, productId, body.get("imageIds"));
        return Result.success();
    }
}
