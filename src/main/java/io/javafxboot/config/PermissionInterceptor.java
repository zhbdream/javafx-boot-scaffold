package io.javafxboot.config;

import io.javafxboot.entity.User;
import io.javafxboot.service.UserService;
import io.javafxboot.util.DialogHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PermissionInterceptor {

    @Autowired
    private UserService userService;

    @Autowired
    private SessionManager sessionManager;

    @Autowired
    private AppConfig appConfig;

    @Autowired
    private UserContext userContext;

    public boolean checkLogin() {
        if (appConfig.getEnableAuth() == null || !appConfig.getEnableAuth()) {
            return true;
        }

        String token = userContext.getCurrentToken();
        if (token == null || !sessionManager.isValid(token)) {
            DialogHelper.showWarning(null, "提示", "登录已过期，请重新登录");
            return false;
        }
        sessionManager.touch(token);
        return true;
    }

    public boolean checkPermission(String permissionCode) {
        if (appConfig.getEnableAuth() == null || !appConfig.getEnableAuth()) {
            return true;
        }

        if (!checkLogin()) {
            return false;
        }

        User user = userContext.getCurrentUser();
        if (user == null) {
            return false;
        }

        boolean hasPermission = userService.hasPermission(user.getId(), permissionCode);
        if (!hasPermission) {
            DialogHelper.showWarning(null, "权限不足", "您没有执行此操作的权限");
        }

        return hasPermission;
    }

    public boolean hasPermission(String permissionCode) {
        if (appConfig.getEnableAuth() == null || !appConfig.getEnableAuth()) {
            return true;
        }
        String token = userContext.getCurrentToken();
        if (token == null || !sessionManager.isValid(token)) {
            return false;
        }
        sessionManager.touch(token);
        User user = userContext.getCurrentUser();
        if (user == null) {
            return false;
        }
        return userService.hasPermission(user.getId(), permissionCode);
    }
}
