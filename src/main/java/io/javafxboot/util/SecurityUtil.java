package io.javafxboot.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 安全工具类（密码加密、验证等）
 * 使用 Spring Security 的 BCryptPasswordEncoder（更可靠）
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
public class SecurityUtil {
    
    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * 密码加密（使用BCrypt）
     *
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    public static String encode(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
    
    /**
     * 密码验证
     *
     * @param rawPassword     原始密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        try {
            if (rawPassword == null || encodedPassword == null) {
                log.warn("密码或哈希值为空 - rawPassword: {}, encodedPassword: {}", rawPassword, encodedPassword);
                return false;
            }
            
            // 去除可能的空格和换行符
            encodedPassword = encodedPassword.trim();
            
            // 检查 BCrypt 格式（应该以 $2a$、$2b$ 或 $2y$ 开头，长度应该是 60）
            if (!encodedPassword.matches("^\\$2[aby]\\$\\d{2}\\$.{53}$")) {
                log.error("密码哈希值格式不正确！");
                log.error("期望格式: $2a$10$... (60个字符)");
                log.error("实际值: [{}] (长度: {})", encodedPassword, encodedPassword.length());
                log.error("是否以$2a$开头: {}", encodedPassword.startsWith("$2a$"));
                return false;
            }
            
            boolean result = passwordEncoder.matches(rawPassword, encodedPassword);
            log.info("密码验证 - 原始密码: {}, 哈希值前20字符: {}..., 结果: {}", 
                    rawPassword, encodedPassword.substring(0, Math.min(20, encodedPassword.length())), result);
            return result;
        } catch (Exception e) {
            log.error("密码验证异常 - 原始密码: {}, 哈希值: {}", rawPassword, encodedPassword, e);
            e.printStackTrace();
            return false;
        }
    }
}

