package io.javafxboot.config;

import io.javafxboot.entity.User;
import io.javafxboot.service.UserService;
import io.javafxboot.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 启动时校验并修复 admin 默认密码（解决 schema 中占位哈希无法登录的问题）
 */
@Slf4j
@Component
public class DefaultAdminInitializer implements ApplicationRunner {

    @Autowired
    private UserService userService;

    @Value("${app.init-default-admin:true}")
    private boolean initDefaultAdmin;

    @Override
    public void run(ApplicationArguments args) {
        if (!initDefaultAdmin) {
            return;
        }
        User admin = userService.getByUsername("admin");
        if (admin == null) {
            return;
        }
        if (!SecurityUtil.matches("admin123", admin.getPassword())) {
            User update = new User();
            update.setId(admin.getId());
            update.setPassword(SecurityUtil.encode("admin123"));
            userService.updateById(update);
            log.info("admin 默认密码已重置为 admin123（仅开发/脚手架用途，生产环境请关闭 app.init-default-admin）");
        }
    }
}
