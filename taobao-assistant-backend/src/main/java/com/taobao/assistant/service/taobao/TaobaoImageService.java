package com.taobao.assistant.service.taobao;

public interface TaobaoImageService {

    /**
     * 上传图片到淘宝图片空间
     * @param accessToken 授权Token
     * @param imageUrl 本地图片URL
     * @return 淘宝图片空间URL
     */
    String uploadImage(String accessToken, String imageUrl);

    /**
     * 上传图片到淘宝/天猫图片空间
     * @param accessToken 授权Token
     * @param imageUrl 本地图片URL
     * @param platform 平台(taobao/tmall)
     * @return 图片空间URL
     */
    String uploadImage(String accessToken, String imageUrl, String platform);

    /**
     * 上传图片到淘宝图片空间（二进制）
     * @param accessToken 授权Token
     * @param imageData 图片二进制数据
     * @param fileName 文件名
     * @return 淘宝图片空间URL
     */
    String uploadImage(String accessToken, byte[] imageData, String fileName);
}
