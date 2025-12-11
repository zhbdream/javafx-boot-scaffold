package io.javafxboot.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/**
 * JSON 工具类
 * 封装 FastJSON 常用操作
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
public class JsonUtil {
    
    /**
     * 对象转JSON字符串
     */
    public static String toJsonString(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return JSON.toJSONString(obj);
        } catch (Exception e) {
            log.error("对象转JSON失败", e);
            return null;
        }
    }
    
    /**
     * 对象转JSON字符串（格式化）
     */
    public static String toJsonStringPretty(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return JSON.toJSONString(obj, true);
        } catch (Exception e) {
            log.error("对象转JSON失败", e);
            return null;
        }
    }
    
    /**
     * JSON字符串转对象
     */
    public static <T> T parseObject(String jsonStr, Class<T> clazz) {
        if (StringUtil.isBlank(jsonStr)) {
            return null;
        }
        try {
            return JSON.parseObject(jsonStr, clazz);
        } catch (Exception e) {
            log.error("JSON转对象失败: {}", jsonStr, e);
            return null;
        }
    }
    
    /**
     * JSON字符串转List
     */
    public static <T> List<T> parseArray(String jsonStr, Class<T> clazz) {
        if (StringUtil.isBlank(jsonStr)) {
            return null;
        }
        try {
            return JSON.parseArray(jsonStr, clazz);
        } catch (Exception e) {
            log.error("JSON转List失败: {}", jsonStr, e);
            return null;
        }
    }
    
    /**
     * JSON字符串转Map
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseMap(String jsonStr) {
        if (StringUtil.isBlank(jsonStr)) {
            return null;
        }
        try {
            return JSON.parseObject(jsonStr, Map.class);
        } catch (Exception e) {
            log.error("JSON转Map失败: {}", jsonStr, e);
            return null;
        }
    }
    
    /**
     * JSON字符串转JSONObject
     */
    public static JSONObject parseObject(String jsonStr) {
        if (StringUtil.isBlank(jsonStr)) {
            return null;
        }
        try {
            return JSON.parseObject(jsonStr);
        } catch (Exception e) {
            log.error("JSON转JSONObject失败: {}", jsonStr, e);
            return null;
        }
    }
    
    /**
     * JSON字符串转JSONArray
     */
    public static JSONArray parseArray(String jsonStr) {
        if (StringUtil.isBlank(jsonStr)) {
            return null;
        }
        try {
            return JSON.parseArray(jsonStr);
        } catch (Exception e) {
            log.error("JSON转JSONArray失败: {}", jsonStr, e);
            return null;
        }
    }
    
    /**
     * 判断字符串是否为有效的JSON
     */
    public static boolean isValidJson(String jsonStr) {
        if (StringUtil.isBlank(jsonStr)) {
            return false;
        }
        try {
            JSON.parse(jsonStr);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 判断字符串是否为有效的JSON对象
     */
    public static boolean isValidJsonObject(String jsonStr) {
        if (StringUtil.isBlank(jsonStr)) {
            return false;
        }
        try {
            JSON.parseObject(jsonStr);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 判断字符串是否为有效的JSON数组
     */
    public static boolean isValidJsonArray(String jsonStr) {
        if (StringUtil.isBlank(jsonStr)) {
            return false;
        }
        try {
            JSON.parseArray(jsonStr);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 格式化JSON字符串
     */
    public static String formatJson(String jsonStr) {
        if (StringUtil.isBlank(jsonStr)) {
            return jsonStr;
        }
        try {
            Object obj = JSON.parse(jsonStr);
            return JSON.toJSONString(obj, true);
        } catch (Exception e) {
            log.error("格式化JSON失败: {}", jsonStr, e);
            return jsonStr;
        }
    }
    
    /**
     * 压缩JSON字符串（去除空白字符）
     */
    public static String compressJson(String jsonStr) {
        if (StringUtil.isBlank(jsonStr)) {
            return jsonStr;
        }
        try {
            Object obj = JSON.parse(jsonStr);
            return JSON.toJSONString(obj);
        } catch (Exception e) {
            log.error("压缩JSON失败: {}", jsonStr, e);
            return jsonStr;
        }
    }
    
    /**
     * 获取JSON对象中的值
     */
    public static Object getValue(String jsonStr, String key) {
        JSONObject jsonObject = parseObject(jsonStr);
        return jsonObject != null ? jsonObject.get(key) : null;
    }
    
    /**
     * 获取JSON对象中的字符串值
     */
    public static String getString(String jsonStr, String key) {
        JSONObject jsonObject = parseObject(jsonStr);
        return jsonObject != null ? jsonObject.getString(key) : null;
    }
    
    /**
     * 获取JSON对象中的整数值
     */
    public static Integer getInteger(String jsonStr, String key) {
        JSONObject jsonObject = parseObject(jsonStr);
        return jsonObject != null ? jsonObject.getInteger(key) : null;
    }
    
    /**
     * 获取JSON对象中的长整数值
     */
    public static Long getLong(String jsonStr, String key) {
        JSONObject jsonObject = parseObject(jsonStr);
        return jsonObject != null ? jsonObject.getLong(key) : null;
    }
    
    /**
     * 获取JSON对象中的布尔值
     */
    public static Boolean getBoolean(String jsonStr, String key) {
        JSONObject jsonObject = parseObject(jsonStr);
        return jsonObject != null ? jsonObject.getBoolean(key) : null;
    }
}

