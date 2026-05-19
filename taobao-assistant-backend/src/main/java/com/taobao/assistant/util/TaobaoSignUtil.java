package com.taobao.assistant.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;

public class TaobaoSignUtil {

    private static final String HMAC_MD5 = "HmacMD5";

    /**
     * 生成淘宝API签名
     * 1. 除sign外所有参数按key字母排序
     * 2. 拼接: app_secret + key1value1key2value2... + app_secret
     * 3. HMAC-MD5加密后转大写
     */
    public static String sign(Map<String, String> params, String appSecret) {
        try {
            TreeMap<String, String> sorted = new TreeMap<>(params);
            StringBuilder sb = new StringBuilder(appSecret);
            for (Map.Entry<String, String> entry : sorted.entrySet()) {
                if ("sign".equals(entry.getKey())) continue;
                sb.append(entry.getKey()).append(entry.getValue());
            }
            sb.append(appSecret);

            Mac mac = Mac.getInstance(HMAC_MD5);
            SecretKeySpec keySpec = new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), HMAC_MD5);
            mac.init(keySpec);
            byte[] hash = mac.doFinal(sb.toString().getBytes(StandardCharsets.UTF_8));

            return bytesToHex(hash).toUpperCase();
        } catch (Exception e) {
            throw new RuntimeException("淘宝API签名失败", e);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
