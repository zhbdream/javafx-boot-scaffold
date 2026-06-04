package io.javafxboot.toolbox.service;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.convert.NumberChineseFormatter;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.crypto.symmetric.AES;
import cn.hutool.crypto.symmetric.DES;
import com.github.houbb.opencc4j.util.ZhConverterUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HtmlUtil;
import cn.hutool.http.Method;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.javafxboot.toolbox.model.ApiTestResult;
import io.javafxboot.toolbox.util.MorseCodeUtil;
import io.javafxboot.toolbox.util.QrCodeUtil;
import javafx.scene.control.TreeItem;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ToolboxService {

    public String formatJson(String input) {
        Object parsed = JSON.parse(trim(input));
        return JSON.toJSONString(parsed, true);
    }

    public void validateJson(String input) {
        JSON.parse(trim(input));
    }

    public TreeItem<String> buildJsonTree(String input) {
        Object parsed = JSON.parse(trim(input));
        TreeItem<String> root = new TreeItem<>("JSON");
        root.setExpanded(true);
        appendJsonNode(root, parsed);
        return root;
    }

    public ApiTestResult sendHttpRequest(String method, String url, Map<String, String> headers, String body) {
        ApiTestResult result = new ApiTestResult();
        long start = System.currentTimeMillis();
        try {
            Method httpMethod = Method.valueOf(method.toUpperCase());
            HttpRequest request = HttpRequest.of(url).method(httpMethod).timeout(30000);
            if (headers != null) {
                headers.forEach(request::header);
            }
            if (body != null && !body.trim().isEmpty()
                    && (httpMethod == Method.POST || httpMethod == Method.PUT || httpMethod == Method.PATCH)) {
                request.body(body);
            }
            HttpResponse response = request.execute();
            result.setStatusCode(response.getStatus());
            result.setResponseHeaders(response.headers().toString());
            String responseBody = response.body();
            result.setResponseBody(prettyIfJson(responseBody));
        } catch (Exception e) {
            result.setErrorMessage(e.getMessage());
        }
        result.setCostMs(System.currentTimeMillis() - start);
        return result;
    }

    public String transformText(String operation, String input, String secretKey) {
        String text = input == null ? "" : input;
        switch (operation) {
            case "Base64 编码":
                return Base64.encode(text);
            case "Base64 解码":
                return Base64.decodeStr(text);
            case "MD5":
                return DigestUtil.md5Hex(text);
            case "Hex 编码":
                return HexUtil.encodeHexStr(text.getBytes(StandardCharsets.UTF_8));
            case "Hex 解码":
                return new String(HexUtil.decodeHex(text.replace(" ", "")), StandardCharsets.UTF_8);
            case "URL 编码":
                return URLUtil.encode(text);
            case "URL 解码":
                return URLUtil.decode(text);
            case "HTML 转义":
                return HtmlUtil.escape(text);
            case "HTML 反转义":
                return HtmlUtil.unescape(text);
            case "摩斯编码":
                return MorseCodeUtil.encode(text);
            case "摩斯解码":
                return MorseCodeUtil.decode(text);
            case "简体转繁体":
                return ZhConverterUtil.toTraditional(text);
            case "繁体转简体":
                return ZhConverterUtil.toSimple(text);
            case "金额大写":
                return amountToChinese(text);
            case "AES 加密":
                return aes(true, text, secretKey);
            case "AES 解密":
                return aes(false, text, secretKey);
            case "DES 加密":
                return des(true, text, secretKey);
            case "DES 解密":
                return des(false, text, secretKey);
            default:
                throw new IllegalArgumentException("未知操作: " + operation);
        }
    }

    public List<String> listCodecOperations() {
        return java.util.Arrays.asList(
                "Base64 编码", "Base64 解码", "MD5",
                "AES 加密", "AES 解密", "DES 加密", "DES 解密",
                "Hex 编码", "Hex 解码",
                "URL 编码", "URL 解码",
                "HTML 转义", "HTML 反转义",
                "摩斯编码", "摩斯解码",
                "简体转繁体", "繁体转简体",
                "金额大写"
        );
    }

    public boolean needsSecretKey(String operation) {
        return operation != null && (operation.startsWith("AES") || operation.startsWith("DES"));
    }

    public BufferedImage generateQrCode(String content, int size, File logoFile) throws Exception {
        return QrCodeUtil.generate(content, size, logoFile);
    }

    public String decodeQrCode(File imageFile) throws Exception {
        return QrCodeUtil.decode(imageFile);
    }

    public Map<String, String> parseHeaders(String headerText) {
        Map<String, String> headers = new LinkedHashMap<>();
        if (headerText == null || headerText.trim().isEmpty()) {
            return headers;
        }
        String[] lines = headerText.split("\\r?\\n");
        for (String line : lines) {
            if (line.trim().isEmpty()) {
                continue;
            }
            int idx = line.indexOf(':');
            if (idx > 0) {
                headers.put(line.substring(0, idx).trim(), line.substring(idx + 1).trim());
            }
        }
        return headers;
    }

    private void appendJsonNode(TreeItem<String> parent, Object value) {
        if (value instanceof JSONObject) {
            JSONObject obj = (JSONObject) value;
            for (Map.Entry<String, Object> entry : obj.entrySet()) {
                Object child = entry.getValue();
                if (child instanceof JSONObject || child instanceof JSONArray) {
                    TreeItem<String> node = new TreeItem<>(entry.getKey());
                    appendJsonNode(node, child);
                    parent.getChildren().add(node);
                } else {
                    parent.getChildren().add(new TreeItem<>(entry.getKey() + ": " + stringify(child)));
                }
            }
        } else if (value instanceof JSONArray) {
            JSONArray array = (JSONArray) value;
            for (int i = 0; i < array.size(); i++) {
                Object child = array.get(i);
                if (child instanceof JSONObject || child instanceof JSONArray) {
                    TreeItem<String> node = new TreeItem<>("[" + i + "]");
                    appendJsonNode(node, child);
                    parent.getChildren().add(node);
                } else {
                    parent.getChildren().add(new TreeItem<>("[" + i + "]: " + stringify(child)));
                }
            }
        }
    }

    private String stringify(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof String) {
            return "\"" + value + "\"";
        }
        return String.valueOf(value);
    }

    private String prettyIfJson(String body) {
        if (body == null || body.trim().isEmpty()) {
            return body;
        }
        try {
            return formatJson(body);
        } catch (Exception e) {
            return body;
        }
    }

    private String amountToChinese(String text) {
        String value = text.trim().replace(",", "");
        double number = Double.parseDouble(value);
        return NumberChineseFormatter.format(number, true, true);
    }

    private String aes(boolean encrypt, String text, String secretKey) {
        requireKey(secretKey, "AES");
        AES aes = new AES(normalizeKey(secretKey, 16).getBytes(StandardCharsets.UTF_8));
        return encrypt ? aes.encryptBase64(text) : aes.decryptStr(text);
    }

    private String des(boolean encrypt, String text, String secretKey) {
        requireKey(secretKey, "DES");
        DES des = new DES(normalizeKey(secretKey, 8).getBytes(StandardCharsets.UTF_8));
        return encrypt ? des.encryptBase64(text) : des.decryptStr(text);
    }

    private void requireKey(String secretKey, String algo) {
        if (secretKey == null || secretKey.trim().isEmpty()) {
            throw new IllegalArgumentException(algo + " 需要填写密钥");
        }
    }

    private String normalizeKey(String key, int length) {
        String value = key.trim();
        if (value.length() >= length) {
            return value.substring(0, length);
        }
        StringBuilder sb = new StringBuilder(value);
        while (sb.length() < length) {
            sb.append('0');
        }
        return sb.toString();
    }

    private String trim(String input) {
        if (input == null) {
            throw new IllegalArgumentException("内容不能为空");
        }
        return input.trim();
    }
}
