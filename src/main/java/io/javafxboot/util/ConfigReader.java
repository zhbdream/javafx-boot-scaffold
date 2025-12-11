package io.javafxboot.util;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;

/**
 * 配置文件读取工具（用于在 Spring 容器启动前读取配置）
 *
 * @author ceadeal
 * @date 2024
 */
public class ConfigReader {
    
    /**
     * 读取 application.yml 中的 app.enable-auth 配置
     *
     * @return 是否启用登录验证，默认返回 false
     */
    public static boolean isAuthEnabled() {
        try {
            InputStream inputStream = ConfigReader.class.getClassLoader()
                    .getResourceAsStream("application.yml");
            if (inputStream == null) {
                return false;
            }
            
            Yaml yaml = new Yaml();
            Map<String, Object> config = yaml.load(inputStream);
            
            if (config != null && config.containsKey("app")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> appConfig = (Map<String, Object>) config.get("app");
                if (appConfig != null && appConfig.containsKey("enable-auth")) {
                    Object enableAuth = appConfig.get("enable-auth");
                    if (enableAuth instanceof Boolean) {
                        return (Boolean) enableAuth;
                    }
                }
            }
        } catch (Exception e) {
            // 如果读取失败，默认返回 false（不启用登录）
            System.err.println("读取配置文件失败，默认不启用登录验证: " + e.getMessage());
        }
        return false;
    }
}

