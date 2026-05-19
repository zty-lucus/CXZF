package com.taobao.assistant.service.storage;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    /**
     * 存储上传的文件
     * @param file 上传的文件
     * @param subDir 子目录
     * @return 可访问的URL
     */
    String store(MultipartFile file, String subDir);

    /**
     * 从URL下载文件并存储
     * @param imageUrl 图片URL
     * @param subDir 子目录
     * @return 可访问的URL
     */
    String downloadAndStore(String imageUrl, String subDir);

    /**
     * 删除文件
     * @param storedUrl 存储URL
     */
    void delete(String storedUrl);

    /**
     * 存储字节数据为文件
     * @param data 字节数据
     * @param subDir 子目录
     * @param extension 文件扩展名
     * @return 可访问的URL
     */
    String storeBytes(byte[] data, String subDir, String extension);
}
