package io.javafxboot.util;

import java.util.regex.Pattern;

/**
 * 验证工具类
 * 提供常用的数据验证方法
 *
 * @author ceadeal
 * @date 2024
 */
public class ValidationUtil {
    
    /**
     * 邮箱正则表达式
     */
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    
    /**
     * 手机号正则表达式（11位，1开头）
     */
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$";
    
    /**
     * URL正则表达式
     */
    private static final String URL_REGEX = "^(https?|ftp)://[^\\s/$.?#].[^\\s]*$";
    
    /**
     * IP地址正则表达式
     */
    private static final String IP_REGEX = "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$";
    
    /**
     * 身份证号正则表达式（18位）
     */
    private static final String ID_CARD_REGEX = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[0-9Xx]$";
    
    /**
     * 中文正则表达式
     */
    private static final String CHINESE_REGEX = "^[\\u4e00-\\u9fa5]+$";
    
    /**
     * 验证邮箱格式
     */
    public static boolean isEmail(String email) {
        if (StringUtil.isBlank(email)) {
            return false;
        }
        return Pattern.matches(EMAIL_REGEX, email);
    }
    
    /**
     * 验证手机号格式
     */
    public static boolean isPhone(String phone) {
        if (StringUtil.isBlank(phone)) {
            return false;
        }
        return Pattern.matches(PHONE_REGEX, phone);
    }
    
    /**
     * 验证URL格式
     */
    public static boolean isUrl(String url) {
        if (StringUtil.isBlank(url)) {
            return false;
        }
        return Pattern.matches(URL_REGEX, url);
    }
    
    /**
     * 验证IP地址格式
     */
    public static boolean isIp(String ip) {
        if (StringUtil.isBlank(ip)) {
            return false;
        }
        return Pattern.matches(IP_REGEX, ip);
    }
    
    /**
     * 验证身份证号格式
     */
    public static boolean isIdCard(String idCard) {
        if (StringUtil.isBlank(idCard)) {
            return false;
        }
        return Pattern.matches(ID_CARD_REGEX, idCard);
    }
    
    /**
     * 验证是否为中文
     */
    public static boolean isChinese(String str) {
        if (StringUtil.isBlank(str)) {
            return false;
        }
        return Pattern.matches(CHINESE_REGEX, str);
    }
    
    /**
     * 验证字符串长度
     */
    public static boolean isLength(String str, int min, int max) {
        if (str == null) {
            return min == 0;
        }
        int length = str.length();
        return length >= min && length <= max;
    }
    
    /**
     * 验证字符串最小长度
     */
    public static boolean isMinLength(String str, int min) {
        if (str == null) {
            return min == 0;
        }
        return str.length() >= min;
    }
    
    /**
     * 验证字符串最大长度
     */
    public static boolean isMaxLength(String str, int max) {
        if (str == null) {
            return true;
        }
        return str.length() <= max;
    }
    
    /**
     * 验证数字范围
     */
    public static boolean isInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }
    
    /**
     * 验证数字范围
     */
    public static boolean isInRange(long value, long min, long max) {
        return value >= min && value <= max;
    }
    
    /**
     * 验证数字范围
     */
    public static boolean isInRange(double value, double min, double max) {
        return value >= min && value <= max;
    }
    
    /**
     * 验证是否为正整数
     */
    public static boolean isPositiveInteger(String str) {
        if (StringUtil.isBlank(str)) {
            return false;
        }
        try {
            int value = Integer.parseInt(str);
            return value > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * 验证是否为非负整数
     */
    public static boolean isNonNegativeInteger(String str) {
        if (StringUtil.isBlank(str)) {
            return false;
        }
        try {
            int value = Integer.parseInt(str);
            return value >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * 验证是否为正数
     */
    public static boolean isPositiveNumber(String str) {
        if (StringUtil.isBlank(str)) {
            return false;
        }
        try {
            double value = Double.parseDouble(str);
            return value > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * 验证是否为非负数
     */
    public static boolean isNonNegativeNumber(String str) {
        if (StringUtil.isBlank(str)) {
            return false;
        }
        try {
            double value = Double.parseDouble(str);
            return value >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * 验证日期格式（yyyy-MM-dd）
     */
    public static boolean isDate(String dateStr) {
        if (StringUtil.isBlank(dateStr)) {
            return false;
        }
        String dateRegex = "^\\d{4}-\\d{2}-\\d{2}$";
        if (!Pattern.matches(dateRegex, dateStr)) {
            return false;
        }
        try {
            DateUtil.parseDate(dateStr);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 验证日期时间格式（yyyy-MM-dd HH:mm:ss）
     */
    public static boolean isDateTime(String dateTimeStr) {
        if (StringUtil.isBlank(dateTimeStr)) {
            return false;
        }
        String dateTimeRegex = "^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$";
        if (!Pattern.matches(dateTimeRegex, dateTimeStr)) {
            return false;
        }
        try {
            DateUtil.parseDateTime(dateTimeStr);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

