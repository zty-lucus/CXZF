package com.taobao.assistant.util;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class HttpClientUtil {

    public static String post(String urlStr, Map<String, String> params) {
        try {
            String body = params.entrySet().stream()
                    .map(e -> urlEncode(e.getKey()) + "=" + urlEncode(e.getValue()))
                    .collect(Collectors.joining("&"));

            URL url = URI.create(urlStr).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
            conn.setRequestProperty("User-Agent", "TaobaoAssistant/1.0");

            conn.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));

            return readResponse(conn);
        } catch (Exception e) {
            log.error("HTTP POST请求失败: {}", urlStr, e);
            throw new RuntimeException("HTTP请求失败: " + e.getMessage(), e);
        }
    }

    public static String get(String urlStr) {
        try {
            URL url = URI.create(urlStr).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            return readResponse(conn);
        } catch (Exception e) {
            log.error("HTTP GET请求失败: {}", urlStr, e);
            throw new RuntimeException("HTTP请求失败: " + e.getMessage(), e);
        }
    }

    public static String get(String urlStr, Map<String, String> headers) {
        try {
            URL url = URI.create(urlStr).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (headers != null) {
                headers.forEach(conn::setRequestProperty);
            }

            return readResponse(conn);
        } catch (Exception e) {
            log.error("HTTP GET请求失败: {}", urlStr, e);
            throw new RuntimeException("HTTP请求失败: " + e.getMessage(), e);
        }
    }

    public static String postJson(String urlStr, String jsonBody, Map<String, String> headers) {
        try {
            URL url = URI.create(urlStr).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(60000);
            conn.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
            conn.setRequestProperty("User-Agent", "TaobaoAssistant/1.0");
            if (headers != null) {
                headers.forEach(conn::setRequestProperty);
            }

            conn.getOutputStream().write(jsonBody.getBytes(StandardCharsets.UTF_8));

            return readResponse(conn);
        } catch (Exception e) {
            log.error("HTTP POST JSON请求失败: {}", urlStr, e);
            throw new RuntimeException("HTTP请求失败: " + e.getMessage(), e);
        }
    }

    public static byte[] download(String urlStr) {
        try {
            URL url = URI.create(urlStr).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            try (InputStream is = conn.getInputStream()) {
                return is.readAllBytes();
            }
        } catch (Exception e) {
            log.error("下载文件失败: {}", urlStr, e);
            throw new RuntimeException("下载失败: " + e.getMessage(), e);
        }
    }

    private static String readResponse(HttpURLConnection conn) throws IOException {
        InputStream is = conn.getResponseCode() >= 400 ? conn.getErrorStream() : conn.getInputStream();
        if (is == null) return "";
        try (is) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String urlEncode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return value;
        }
    }
}
