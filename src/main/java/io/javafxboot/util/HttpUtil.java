package io.javafxboot.util;

import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * HTTP 请求工具类
 * 提供简单的 HTTP GET/POST 请求功能
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
public class HttpUtil {
    
    /**
     * 默认连接超时时间（毫秒）
     */
    private static final int DEFAULT_CONNECT_TIMEOUT = 10000;
    
    /**
     * 默认读取超时时间（毫秒）
     */
    private static final int DEFAULT_READ_TIMEOUT = 30000;
    
    /**
     * GET 请求
     */
    public static String get(String url) {
        return get(url, null);
    }
    
    /**
     * GET 请求（带请求头）
     */
    public static String get(String url, Map<String, String> headers) {
        try {
            HttpURLConnection connection = createConnection(url, "GET", headers);
            return readResponse(connection);
        } catch (Exception e) {
            log.error("GET请求失败: {}", url, e);
            return null;
        }
    }
    
    /**
     * POST 请求（JSON）
     */
    public static String postJson(String url, String jsonBody) {
        return postJson(url, jsonBody, null);
    }
    
    /**
     * POST 请求（JSON，带请求头）
     */
    public static String postJson(String url, String jsonBody, Map<String, String> headers) {
        try {
            HttpURLConnection connection = createConnection(url, "POST", headers);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            
            if (StringUtil.isNotBlank(jsonBody)) {
                connection.setDoOutput(true);
                try (OutputStream os = connection.getOutputStream()) {
                    os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
                }
            }
            
            return readResponse(connection);
        } catch (Exception e) {
            log.error("POST请求失败: {}", url, e);
            return null;
        }
    }
    
    /**
     * POST 请求（表单数据）
     */
    public static String postForm(String url, Map<String, String> formData) {
        return postForm(url, formData, null);
    }
    
    /**
     * POST 请求（表单数据，带请求头）
     */
    public static String postForm(String url, Map<String, String> formData, Map<String, String> headers) {
        try {
            HttpURLConnection connection = createConnection(url, "POST", headers);
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            
            if (formData != null && !formData.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<String, String> entry : formData.entrySet()) {
                    if (sb.length() > 0) {
                        sb.append("&");
                    }
                    sb.append(entry.getKey()).append("=").append(java.net.URLEncoder.encode(entry.getValue(), "UTF-8"));
                }
                
                connection.setDoOutput(true);
                try (OutputStream os = connection.getOutputStream()) {
                    os.write(sb.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
            
            return readResponse(connection);
        } catch (Exception e) {
            log.error("POST表单请求失败: {}", url, e);
            return null;
        }
    }
    
    /**
     * 创建HTTP连接
     */
    private static HttpURLConnection createConnection(String urlStr, String method, Map<String, String> headers) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(DEFAULT_CONNECT_TIMEOUT);
        connection.setReadTimeout(DEFAULT_READ_TIMEOUT);
        connection.setRequestProperty("User-Agent", "Mozilla/5.0");
        
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                connection.setRequestProperty(entry.getKey(), entry.getValue());
            }
        }
        
        return connection;
    }
    
    /**
     * 读取响应内容
     */
    private static String readResponse(HttpURLConnection connection) throws Exception {
        int responseCode = connection.getResponseCode();
        if (responseCode >= 200 && responseCode < 300) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                return response.toString();
            }
        } else {
            log.warn("HTTP请求失败，状态码: {}", responseCode);
            return null;
        }
    }
}

