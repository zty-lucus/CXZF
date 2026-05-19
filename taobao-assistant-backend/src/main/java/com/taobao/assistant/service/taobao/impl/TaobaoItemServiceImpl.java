package com.taobao.assistant.service.taobao.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.taobao.assistant.entity.Product;
import com.taobao.assistant.service.taobao.TaobaoApiService;
import com.taobao.assistant.service.taobao.TaobaoItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaobaoItemServiceImpl implements TaobaoItemService {

    private final TaobaoApiService taobaoApiService;

    @Override
    public Long publishItem(String accessToken, Product product) {
        return publishItem(accessToken, product, "taobao");
    }

    @Override
    public Long publishItem(String accessToken, Product product, String platform) {
        try {
            Map<String, String> params = new HashMap<>();

            // 基本信息
            params.put("title", truncate(product.getTitle(), 200));
            params.put("price", product.getPrice().toPlainString());
            params.put("num", String.valueOf(product.getStockNum() != null ? product.getStockNum() : 9999));

            // 商品描述
            if (product.getDescription() != null) {
                params.put("description", product.getDescription());
            }

            // 类目ID
            if (product.getTaobaoCatId() != null) {
                params.put("cid", product.getTaobaoCatId().toString());
            }

            // SKU属性
            if (product.getSkuList() != null) {
                params.put("sku_properties", product.getSkuList());
            }

            // 商品属性
            if (product.getProps() != null) {
                params.put("props", product.getProps());
            }

            // 商品状态：放入仓库
            params.put("stuff_status", "new");
            params.put("approval_status", "instock");

            // 根据平台选择API方法
            String apiMethod = "tmall".equals(platform) ? "tmall.item.add" : "taobao.item.add";

            JsonNode result = taobaoApiService.callApi(apiMethod, accessToken, params, platform);

            // 解析响应
            String responseKey = "tmall".equals(platform) ? "tmall_item_add_response" : "item_add_response";
            if (result.has(responseKey)) {
                JsonNode response = result.get(responseKey);
                if (response.has("item")) {
                    JsonNode item = response.get("item");
                    Long numIid = item.has("num_iid") ? item.get("num_iid").asLong() : null;
                    log.info("商品发布{}成功: num_iid={}", platform, numIid);
                    return numIid;
                }
            }

            throw new RuntimeException(platform + "商品发布响应格式异常");
        } catch (Exception e) {
            log.error("发布商品到{}失败: {}", platform, product.getTitle(), e);
            throw new RuntimeException("商品发布失败: " + e.getMessage(), e);
        }
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() > maxLen ? text.substring(0, maxLen) : text;
    }
}
