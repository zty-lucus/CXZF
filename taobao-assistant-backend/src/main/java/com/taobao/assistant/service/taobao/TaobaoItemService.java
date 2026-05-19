package com.taobao.assistant.service.taobao;

import com.taobao.assistant.entity.Product;

public interface TaobaoItemService {

    /**
     * 发布商品到淘宝
     * @param accessToken 授权Token
     * @param product 商品信息
     * @return 淘宝商品数字ID (num_iid)
     */
    Long publishItem(String accessToken, Product product);

    /**
     * 发布商品到淘宝/天猫
     * @param accessToken 授权Token
     * @param product 商品信息
     * @param platform 平台(taobao/tmall)
     * @return 商品数字ID (num_iid)
     */
    Long publishItem(String accessToken, Product product, String platform);
}
