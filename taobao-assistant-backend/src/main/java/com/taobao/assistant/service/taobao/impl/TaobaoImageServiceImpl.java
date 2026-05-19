package com.taobao.assistant.service.taobao.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.taobao.assistant.service.taobao.TaobaoApiService;
import com.taobao.assistant.service.taobao.TaobaoImageService;
import com.taobao.assistant.util.HttpClientUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaobaoImageServiceImpl implements TaobaoImageService {

    private final TaobaoApiService taobaoApiService;

    @Override
    public String uploadImage(String accessToken, String imageUrl) {
        return uploadImage(accessToken, imageUrl, "taobao");
    }

    @Override
    public String uploadImage(String accessToken, String imageUrl, String platform) {
        try {
            byte[] imageData = HttpClientUtil.download(imageUrl);
            String fileName = extractFileName(imageUrl);
            return uploadImage(accessToken, imageData, fileName, platform);
        } catch (Exception e) {
            log.error("下载并上传图片到{}失败: {}", platform, imageUrl, e);
            throw new RuntimeException("图片上传失败: " + e.getMessage(), e);
        }
    }

    @Override
    public String uploadImage(String accessToken, byte[] imageData, String fileName) {
        return uploadImage(accessToken, imageData, fileName, "taobao");
    }

    public String uploadImage(String accessToken, byte[] imageData, String fileName, String platform) {
        try {
            String base64Image = Base64.getEncoder().encodeToString(imageData);

            Map<String, String> params = new HashMap<>();
            params.put("picture_category_id", "0");
            params.put("image_input_title", fileName);
            params.put("image_input", base64Image);

            JsonNode result = taobaoApiService.callApi("taobao.picture.upload", accessToken, params, platform);

            if (result.has("picture_upload_response")) {
                JsonNode response = result.get("picture_upload_response");
                if (response.has("picture")) {
                    JsonNode picture = response.get("picture");
                    String pictureUrl = picture.has("picture_path") ? picture.get("picture_path").asText() : "";
                    log.info("图片上传{}成功: {}", platform, pictureUrl);
                    return pictureUrl;
                }
            }

            throw new RuntimeException(platform + "图片上传响应格式异常");
        } catch (Exception e) {
            log.error("上传图片到{}失败", platform, e);
            throw new RuntimeException("图片上传失败: " + e.getMessage(), e);
        }
    }

    private String extractFileName(String url) {
        String path = url.contains("?") ? url.substring(0, url.indexOf("?")) : url;
        String name = path.substring(path.lastIndexOf("/") + 1);
        return name.isEmpty() ? "image.jpg" : name;
    }
}
