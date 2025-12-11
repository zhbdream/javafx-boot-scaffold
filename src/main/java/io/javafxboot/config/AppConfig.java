package io.javafxboot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 应用配置类
 *
 * @author ceadeal
 * @date 2024
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppConfig {
    
    /**
     * 是否启用登录验证
     * true: 需要登录才能使用
     * false: 跳过登录，直接进入主界面
     */
    private Boolean enableAuth = true;
    
    /**
     * JWT Token 密钥
     */
    private String jwtSecret;
    
    /**
     * Token 过期时间（小时）
     */
    private Integer jwtExpiration = 24;
}

