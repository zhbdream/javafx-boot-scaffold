package io.javafxboot.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 安全工具类（密码加密、验证等）
 */
@Slf4j
public class SecurityUtil {

    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public static String encode(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    public static boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        encodedPassword = encodedPassword.trim();
        if (!encodedPassword.matches("^\\$2[aby]\\$\\d{2}\\$.{53}$")) {
            log.warn("密码哈希格式不正确");
            return false;
        }
        try {
            return passwordEncoder.matches(rawPassword, encodedPassword);
        } catch (Exception e) {
            log.error("密码验证异常", e);
            return false;
        }
    }
}
