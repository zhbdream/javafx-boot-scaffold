package io.javafxboot.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 字符串工具类
 * 提供常用的字符串操作方法
 *
 * @author ceadeal
 * @date 2024
 */
public class StringUtil {
    
    /**
     * 判断字符串是否为空（null 或空字符串）
     */
    public static boolean isEmpty(String str) {
        return str == null || str.isEmpty();
    }
    
    /**
     * 判断字符串是否不为空
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }
    
    /**
     * 判断字符串是否为空白（null、空字符串或只包含空白字符）
     */
    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    /**
     * 判断字符串是否不为空白
     */
    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }
    
    /**
     * 去除字符串首尾空白
     */
    public static String trim(String str) {
        return str == null ? null : str.trim();
    }
    
    /**
     * 去除字符串首尾空白，如果为null则返回空字符串
     */
    public static String trimToEmpty(String str) {
        return str == null ? "" : str.trim();
    }
    
    /**
     * 去除字符串首尾空白，如果为null或空则返回null
     */
    public static String trimToNull(String str) {
        String trimmed = trim(str);
        return isEmpty(trimmed) ? null : trimmed;
    }
    
    /**
     * 字符串转大写
     */
    public static String toUpperCase(String str) {
        return str == null ? null : str.toUpperCase();
    }
    
    /**
     * 字符串转小写
     */
    public static String toLowerCase(String str) {
        return str == null ? null : str.toLowerCase();
    }
    
    /**
     * 首字母大写
     */
    public static String capitalize(String str) {
        if (isEmpty(str)) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
    
    /**
     * 首字母小写
     */
    public static String uncapitalize(String str) {
        if (isEmpty(str)) {
            return str;
        }
        return str.substring(0, 1).toLowerCase() + str.substring(1);
    }
    
    /**
     * 判断字符串是否以指定前缀开头
     */
    public static boolean startsWith(String str, String prefix) {
        if (str == null || prefix == null) {
            return false;
        }
        return str.startsWith(prefix);
    }
    
    /**
     * 判断字符串是否以指定后缀结尾
     */
    public static boolean endsWith(String str, String suffix) {
        if (str == null || suffix == null) {
            return false;
        }
        return str.endsWith(suffix);
    }
    
    /**
     * 判断字符串是否包含指定子串
     */
    public static boolean contains(String str, String searchStr) {
        if (str == null || searchStr == null) {
            return false;
        }
        return str.contains(searchStr);
    }
    
    /**
     * 判断字符串是否包含指定字符
     */
    public static boolean contains(String str, char searchChar) {
        if (str == null) {
            return false;
        }
        return str.indexOf(searchChar) >= 0;
    }
    
    /**
     * 替换字符串
     */
    public static String replace(String str, String searchStr, String replacement) {
        if (str == null || searchStr == null || replacement == null) {
            return str;
        }
        return str.replace(searchStr, replacement);
    }
    
    /**
     * 替换所有匹配的字符串
     */
    public static String replaceAll(String str, String regex, String replacement) {
        if (str == null || regex == null || replacement == null) {
            return str;
        }
        return str.replaceAll(regex, replacement);
    }
    
    /**
     * 截取字符串
     */
    public static String substring(String str, int start) {
        if (str == null) {
            return null;
        }
        if (start < 0) {
            start = 0;
        }
        if (start >= str.length()) {
            return "";
        }
        return str.substring(start);
    }
    
    /**
     * 截取字符串
     */
    public static String substring(String str, int start, int end) {
        if (str == null) {
            return null;
        }
        if (start < 0) {
            start = 0;
        }
        if (end > str.length()) {
            end = str.length();
        }
        if (start >= end) {
            return "";
        }
        return str.substring(start, end);
    }
    
    /**
     * 左填充字符串
     */
    public static String leftPad(String str, int size, char padChar) {
        if (str == null) {
            return null;
        }
        int pads = size - str.length();
        if (pads <= 0) {
            return str;
        }
        return repeat(padChar, pads) + str;
    }
    
    /**
     * 右填充字符串
     */
    public static String rightPad(String str, int size, char padChar) {
        if (str == null) {
            return null;
        }
        int pads = size - str.length();
        if (pads <= 0) {
            return str;
        }
        return str + repeat(padChar, pads);
    }
    
    /**
     * 重复字符
     */
    public static String repeat(char ch, int count) {
        if (count <= 0) {
            return "";
        }
        char[] buf = new char[count];
        for (int i = 0; i < count; i++) {
            buf[i] = ch;
        }
        return new String(buf);
    }
    
    /**
     * 重复字符串
     */
    public static String repeat(String str, int count) {
        if (str == null || count <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    
    /**
     * 分割字符串
     */
    public static String[] split(String str, String separator) {
        if (str == null) {
            return null;
        }
        if (separator == null) {
            return new String[]{str};
        }
        return str.split(Pattern.quote(separator));
    }
    
    /**
     * 分割字符串并返回List
     */
    public static List<String> splitToList(String str, String separator) {
        String[] array = split(str, separator);
        if (array == null) {
            return null;
        }
        List<String> list = new ArrayList<>();
        for (String s : array) {
            list.add(s);
        }
        return list;
    }
    
    /**
     * 连接字符串数组
     */
    public static String join(String[] array, String separator) {
        if (array == null) {
            return null;
        }
        if (separator == null) {
            separator = "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < array.length; i++) {
            if (i > 0) {
                sb.append(separator);
            }
            sb.append(array[i]);
        }
        return sb.toString();
    }
    
    /**
     * 连接字符串列表
     */
    public static String join(List<String> list, String separator) {
        if (list == null) {
            return null;
        }
        if (separator == null) {
            separator = "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(separator);
            }
            sb.append(list.get(i));
        }
        return sb.toString();
    }
    
    /**
     * 判断是否为数字
     */
    public static boolean isNumeric(String str) {
        if (isBlank(str)) {
            return false;
        }
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * 判断是否为整数
     */
    public static boolean isInteger(String str) {
        if (isBlank(str)) {
            return false;
        }
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * 判断是否为邮箱格式
     */
    public static boolean isEmail(String str) {
        if (isBlank(str)) {
            return false;
        }
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return Pattern.matches(emailRegex, str);
    }
    
    /**
     * 判断是否为手机号格式（11位数字）
     */
    public static boolean isPhone(String str) {
        if (isBlank(str)) {
            return false;
        }
        String phoneRegex = "^1[3-9]\\d{9}$";
        return Pattern.matches(phoneRegex, str);
    }
    
    /**
     * 判断是否为URL格式
     */
    public static boolean isUrl(String str) {
        if (isBlank(str)) {
            return false;
        }
        String urlRegex = "^(https?|ftp)://[^\\s/$.?#].[^\\s]*$";
        return Pattern.matches(urlRegex, str);
    }
    
    /**
     * 隐藏手机号中间4位
     */
    public static String hidePhone(String phone) {
        if (isBlank(phone) || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
    
    /**
     * 隐藏邮箱中间部分
     */
    public static String hideEmail(String email) {
        if (isBlank(email) || !email.contains("@")) {
            return email;
        }
        int atIndex = email.indexOf("@");
        String prefix = email.substring(0, Math.min(3, atIndex));
        return prefix + "***" + email.substring(atIndex);
    }
    
    /**
     * 获取字符串长度（null安全）
     */
    public static int length(String str) {
        return str == null ? 0 : str.length();
    }
    
    /**
     * 去除HTML标签
     */
    public static String stripHtml(String html) {
        if (isBlank(html)) {
            return html;
        }
        return html.replaceAll("<[^>]+>", "");
    }
}

