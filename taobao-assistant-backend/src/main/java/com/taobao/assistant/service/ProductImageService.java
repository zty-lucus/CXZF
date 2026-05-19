package com.taobao.assistant.service;

import com.taobao.assistant.dto.response.ImageResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductImageService {

    List<ImageResponse> getImages(Long productId, Integer imageType);

    ImageResponse uploadImage(Long userId, Long productId, MultipartFile file, Integer imageType);

    ImageResponse downloadFromUrl(Long userId, Long productId, String imageUrl, Integer imageType);

    List<ImageResponse> batchDownload(Long userId, Long productId, List<String> imageUrls, Integer imageType);

    void deleteImage(Long userId, Long imageId);

    void updateSortOrder(Long userId, Long productId, List<Long> imageIds);
}
