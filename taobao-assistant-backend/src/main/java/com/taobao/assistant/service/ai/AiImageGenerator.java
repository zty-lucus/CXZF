package com.taobao.assistant.service.ai;

import java.util.List;

public interface AiImageGenerator {

    /**
     * AI抠图 - 移除图片背景
     * @param imageUrl 原始图片URL
     * @return 抠图后的图片URL(透明背景PNG)
     */
    String removeBackground(String imageUrl);

    /**
     * AI生成商品主图 - 将抠图后的产品合成到新场景
     * @param foregroundImageUrl 抠图后的商品图片URL
     * @param styleType 风格类型
     * @param stylePrompt 风格描述提示词
     * @param referenceImageUrl 参考图片URL(竞品图片,可选)
     * @return 生成的图片URL列表
     */
    List<String> generateProductImages(
            String foregroundImageUrl,
            String styleType,
            String stylePrompt,
            String referenceImageUrl
    );
}
