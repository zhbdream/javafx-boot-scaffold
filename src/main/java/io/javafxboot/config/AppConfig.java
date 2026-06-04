package io.javafxboot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppConfig {

    private Boolean enableAuth = true;

    private Boolean initDefaultAdmin = true;

    /** 启动时补全 OPERATE_LOG 等缺失权限 */
    private Boolean initRbacData = true;

    private LoginProperties login = new LoginProperties();

    private SessionProperties session = new SessionProperties();

    private ThemeProperties theme = new ThemeProperties();

    @Data
    public static class ThemeProperties {
        private String mode = "dark";
        private Boolean materialStyle = true;
        private String primaryColor = "#0891b2";
        private String accentColor = "#6366f1";
        private String backgroundColor = "#0b1120";
        private String surfaceColor = "#151d2e";
        /** 0=自动 HiDPI，1.0~2.0 手动缩放 */
        private Double uiScale = 0D;
    }

    @Data
    public static class LoginProperties {
        /** 最大连续失败次数，超过则锁定 */
        private Integer maxAttempts = 5;
        /** 锁定时长（分钟） */
        private Integer lockMinutes = 15;
    }

    @Data
    public static class SessionProperties {
        /** Session 超时（分钟），滑动续期 */
        private Integer timeoutMinutes = 120;
    }
}
