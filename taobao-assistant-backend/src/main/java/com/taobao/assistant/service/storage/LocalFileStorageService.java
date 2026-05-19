package com.taobao.assistant.service.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Service
public class LocalFileStorageService implements FileStorageService {

    @Value("${app.storage.local.path}")
    private String storagePath;

    @Value("${app.storage.local.url-prefix}")
    private String urlPrefix;

    @Override
    public String store(MultipartFile file, String subDir) {
        try {
            String fileName = generateFileName(file.getOriginalFilename());
            String relativePath = subDir + "/" + fileName;
            String fullPath = storagePath + "/" + relativePath;

            Path dir = Paths.get(storagePath, subDir);
            Files.createDirectories(dir);
            Files.write(Paths.get(fullPath), file.getBytes());

            return urlPrefix + "/" + relativePath;
        } catch (IOException e) {
            log.error("文件存储失败", e);
            throw new RuntimeException("文件存储失败: " + e.getMessage());
        }
    }

    @Override
    public String downloadAndStore(String imageUrl, String subDir) {
        try {
            URL url = URI.create(imageUrl).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            String contentType = conn.getContentType();
            String ext = getExtensionFromContentType(contentType);
            if ("unknown".equals(ext)) {
                ext = getExtensionFromUrl(imageUrl);
            }

            byte[] data;
            try (InputStream is = conn.getInputStream()) {
                data = is.readAllBytes();
            }

            String fileName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 4) + "." + ext;
            String relativePath = subDir + "/" + fileName;
            String fullPath = storagePath + "/" + relativePath;

            Path dir = Paths.get(storagePath, subDir);
            Files.createDirectories(dir);
            Files.write(Paths.get(fullPath), data);

            return urlPrefix + "/" + relativePath;
        } catch (Exception e) {
            log.error("下载图片失败: {}", imageUrl, e);
            throw new RuntimeException("下载图片失败: " + e.getMessage());
        }
    }

    @Override
    public String storeBytes(byte[] data, String subDir, String extension) {
        try {
            String fileName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 4) + "." + extension;
            String relativePath = subDir + "/" + fileName;
            String fullPath = storagePath + "/" + relativePath;

            Path dir = Paths.get(storagePath, subDir);
            Files.createDirectories(dir);
            Files.write(Paths.get(fullPath), data);

            return urlPrefix + "/" + relativePath;
        } catch (IOException e) {
            log.error("字节数据存储失败", e);
            throw new RuntimeException("文件存储失败: " + e.getMessage());
        }
    }

    @Override
    public void delete(String storedUrl) {
        if (storedUrl == null || !storedUrl.startsWith(urlPrefix)) return;
        String relativePath = storedUrl.substring(urlPrefix.length() + 1);
        try {
            Files.deleteIfExists(Paths.get(storagePath, relativePath));
        } catch (IOException e) {
            log.warn("删除文件失败: {}", storedUrl, e);
        }
    }

    private String generateFileName(String originalName) {
        String ext = "jpg";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf(".") + 1);
        }
        return System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 4) + "." + ext;
    }

    private String getExtensionFromContentType(String contentType) {
        if (contentType == null) return "unknown";
        return switch (contentType) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            case "image/gif" -> "gif";
            case "image/webp" -> "webp";
            default -> "unknown";
        };
    }

    private String getExtensionFromUrl(String url) {
        if (url == null || !url.contains(".")) return "jpg";
        String path = url.contains("?") ? url.substring(0, url.indexOf("?")) : url;
        String ext = path.substring(path.lastIndexOf(".") + 1).toLowerCase();
        if (ext.length() > 5) return "jpg";
        return ext;
    }
}
