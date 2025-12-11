package io.javafxboot.util;

import java.util.Collection;
import java.util.Random;

/**
 * 随机数工具类
 * 提供常用的随机数生成方法
 *
 * @author ceadeal
 * @date 2024
 */
public class RandomUtil {
    
    private static final Random RANDOM = new Random();
    
    /**
     * 生成随机整数（0 到 max-1）
     */
    public static int randomInt(int max) {
        return RANDOM.nextInt(max);
    }
    
    /**
     * 生成随机整数（min 到 max）
     */
    public static int randomInt(int min, int max) {
        if (min >= max) {
            return min;
        }
        return RANDOM.nextInt(max - min + 1) + min;
    }
    
    /**
     * 生成随机长整数
     */
    public static long randomLong() {
        return RANDOM.nextLong();
    }
    
    /**
     * 生成随机长整数（min 到 max）
     */
    public static long randomLong(long min, long max) {
        if (min >= max) {
            return min;
        }
        return min + (long) (RANDOM.nextDouble() * (max - min + 1));
    }
    
    /**
     * 生成随机浮点数（0.0 到 1.0）
     */
    public static double randomDouble() {
        return RANDOM.nextDouble();
    }
    
    /**
     * 生成随机浮点数（min 到 max）
     */
    public static double randomDouble(double min, double max) {
        if (min >= max) {
            return min;
        }
        return min + RANDOM.nextDouble() * (max - min);
    }
    
    /**
     * 生成随机布尔值
     */
    public static boolean randomBoolean() {
        return RANDOM.nextBoolean();
    }
    
    /**
     * 生成随机字符串（数字和字母）
     */
    public static String randomString(int length) {
        return randomString(length, "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ");
    }
    
    /**
     * 生成随机字符串（指定字符集）
     */
    public static String randomString(int length, String chars) {
        if (length <= 0 || StringUtil.isBlank(chars)) {
            return "";
        }
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    /**
     * 生成随机数字字符串
     */
    public static String randomNumberString(int length) {
        return randomString(length, "0123456789");
    }
    
    /**
     * 生成随机字母字符串
     */
    public static String randomLetterString(int length) {
        return randomString(length, "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ");
    }
    
    /**
     * 生成随机小写字母字符串
     */
    public static String randomLowerCaseString(int length) {
        return randomString(length, "abcdefghijklmnopqrstuvwxyz");
    }
    
    /**
     * 生成随机大写字母字符串
     */
    public static String randomUpperCaseString(int length) {
        return randomString(length, "ABCDEFGHIJKLMNOPQRSTUVWXYZ");
    }
    
    /**
     * 生成UUID字符串（简化版，32位十六进制）
     */
    public static String randomUuid() {
        return randomString(32, "0123456789abcdef");
    }
    
    /**
     * 生成随机手机号
     */
    public static String randomPhone() {
        String[] prefixes = {"130", "131", "132", "133", "134", "135", "136", "137", "138", "139",
                "150", "151", "152", "153", "155", "156", "157", "158", "159",
                "180", "181", "182", "183", "184", "185", "186", "187", "188", "189"};
        String prefix = prefixes[RANDOM.nextInt(prefixes.length)];
        return prefix + randomNumberString(8);
    }
    
    /**
     * 生成随机邮箱
     */
    public static String randomEmail() {
        String[] domains = {"gmail.com", "qq.com", "163.com", "126.com", "sina.com", "outlook.com"};
        String username = randomLowerCaseString(RANDOM.nextInt(8) + 5); // 5-12位
        String domain = domains[RANDOM.nextInt(domains.length)];
        return username + "@" + domain;
    }
    
    /**
     * 从数组中随机选择一个元素
     */
    public static <T> T randomChoice(T[] array) {
        if (array == null || array.length == 0) {
            return null;
        }
        return array[RANDOM.nextInt(array.length)];
    }
    
    /**
     * 从集合中随机选择一个元素
     */
    public static <T> T randomChoice(Collection<T> collection) {
        if (CollectionUtil.isEmpty(collection)) {
            return null;
        }
        int index = RANDOM.nextInt(collection.size());
        int i = 0;
        for (T element : collection) {
            if (i == index) {
                return element;
            }
            i++;
        }
        return null;
    }
}

