package com.taobao.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taobao.assistant.common.exception.BusinessException;
import com.taobao.assistant.common.result.ResultCode;
import com.taobao.assistant.dto.response.ImageResponse;
import com.taobao.assistant.entity.Product;
import com.taobao.assistant.entity.ProductImage;
import com.taobao.assistant.mapper.ProductImageMapper;
import com.taobao.assistant.mapper.ProductMapper;
import com.taobao.assistant.service.ProductImageService;
import com.taobao.assistant.service.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductImageServiceImpl implements ProductImageService {

    private final ProductImageMapper productImageMapper;
    private final ProductMapper productMapper;
    private final FileStorageService fileStorageService;

    @Override
    public List<ImageResponse> getImages(Long productId, Integer imageType) {
        LambdaQueryWrapper<ProductImage> wrapper = new LambdaQueryWrapper<ProductImage>()
                .eq(ProductImage::getProductId, productId)
                .eq(imageType != null, ProductImage::getImageType, imageType)
                .orderByAsc(ProductImage::getSortOrder);

        return productImageMapper.selectList(wrapper).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ImageResponse uploadImage(Long userId, Long productId, MultipartFile file, Integer imageType) {
        validateProduct(userId, productId);

        String subDir = "products/" + productId + "/" + (imageType == 1 ? "main" : imageType == 2 ? "detail" : "sku");
        String storedUrl = fileStorageService.store(file, subDir);

        ProductImage image = new ProductImage();
        image.setProductId(productId);
        image.setImageType(imageType);
        image.setStoredUrl(storedUrl);
        image.setFileName(file.getOriginalFilename());
        image.setFileSize(file.getSize());

        try {
            BufferedImage buf = ImageIO.read(new ByteArrayInputStream(file.getBytes()));
            if (buf != null) {
                image.setWidth(buf.getWidth());
                image.setHeight(buf.getHeight());
            }
        } catch (Exception ignored) {}

        // 设置排序：当前最大排序+1
        List<ProductImage> existing = productImageMapper.selectList(
                new LambdaQueryWrapper<ProductImage>()
                        .eq(ProductImage::getProductId, productId)
                        .eq(ProductImage::getImageType, imageType)
                        .orderByDesc(ProductImage::getSortOrder)
                        .last("LIMIT 1")
        );
        int maxSort = existing.isEmpty() ? 0 : existing.get(0).getSortOrder() + 1;
        image.setSortOrder(maxSort);

        productImageMapper.insert(image);
        return toResponse(image);
    }

    @Override
    @Transactional
    public ImageResponse downloadFromUrl(Long userId, Long productId, String imageUrl, Integer imageType) {
        validateProduct(userId, productId);

        String subDir = "products/" + productId + "/" + (imageType == 1 ? "main" : imageType == 2 ? "detail" : "sku");
        String storedUrl = fileStorageService.downloadAndStore(imageUrl, subDir);

        ProductImage image = new ProductImage();
        image.setProductId(productId);
        image.setImageType(imageType);
        image.setOriginalUrl(imageUrl);
        image.setStoredUrl(storedUrl);

        List<ProductImage> existing = productImageMapper.selectList(
                new LambdaQueryWrapper<ProductImage>()
                        .eq(ProductImage::getProductId, productId)
                        .eq(ProductImage::getImageType, imageType)
                        .orderByDesc(ProductImage::getSortOrder)
                        .last("LIMIT 1")
        );
        int maxSort = existing.isEmpty() ? 0 : existing.get(0).getSortOrder() + 1;
        image.setSortOrder(maxSort);

        productImageMapper.insert(image);
        return toResponse(image);
    }

    @Override
    @Transactional
    public List<ImageResponse> batchDownload(Long userId, Long productId, List<String> imageUrls, Integer imageType) {
        validateProduct(userId, productId);

        List<ImageResponse> results = new ArrayList<>();
        for (String url : imageUrls) {
            try {
                results.add(downloadFromUrl(userId, productId, url, imageType));
            } catch (Exception e) {
                log.warn("下载图片失败，跳过: {}", url, e);
            }
        }
        return results;
    }

    @Override
    @Transactional
    public void deleteImage(Long userId, Long imageId) {
        ProductImage image = productImageMapper.selectById(imageId);
        if (image == null) throw new BusinessException(ResultCode.FILE_NOT_FOUND);

        Product product = productMapper.selectById(image.getProductId());
        if (product == null || !product.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        fileStorageService.delete(image.getStoredUrl());
        productImageMapper.deleteById(imageId);
    }

    @Override
    @Transactional
    public void updateSortOrder(Long userId, Long productId, List<Long> imageIds) {
        validateProduct(userId, productId);

        for (int i = 0; i < imageIds.size(); i++) {
            ProductImage image = productImageMapper.selectById(imageIds.get(i));
            if (image != null && image.getProductId().equals(productId)) {
                image.setSortOrder(i);
                productImageMapper.updateById(image);
            }
        }
    }

    private void validateProduct(Long userId, Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || !product.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
    }

    private ImageResponse toResponse(ProductImage img) {
        ImageResponse resp = new ImageResponse();
        BeanUtils.copyProperties(img, resp);
        return resp;
    }
}
