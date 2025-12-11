package io.javafxboot.config;

import io.javafxboot.ctrl.LoginCtrl;
import io.javafxboot.entity.User;
import io.javafxboot.service.UserService;
import javafx.scene.control.Alert;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 权限拦截器（用于 JavaFX 界面权限控制）
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Component
public class PermissionInterceptor {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private SessionManager sessionManager;
    
    @Autowired
    private AppConfig appConfig;
    
    /**
     * 检查用户是否已登录
     *
     * @return 是否已登录
     */
    public boolean checkLogin() {
        // 如果未启用登录验证，直接返回 true
        if (appConfig.getEnableAuth() == null || !appConfig.getEnableAuth()) {
            return true;
        }
        
        String token = LoginCtrl.getCurrentToken();
        if (token == null || !sessionManager.isValid(token)) {
            showAlert("提示", "请先登录", Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }
    
    /**
     * 检查用户是否有指定权限
     *
     * @param permissionCode 权限编码
     * @return 是否有权限
     */
    public boolean checkPermission(String permissionCode) {
        // 如果未启用登录验证，直接返回 true（跳过权限检查）
        if (appConfig.getEnableAuth() == null || !appConfig.getEnableAuth()) {
            return true;
        }
        
        if (!checkLogin()) {
            return false;
        }
        
        User user = LoginCtrl.getCurrentUser();
        if (user == null) {
            return false;
        }
        
        boolean hasPermission = userService.hasPermission(user.getId(), permissionCode);
        if (!hasPermission) {
            showAlert("权限不足", "您没有执行此操作的权限", Alert.AlertType.WARNING);
        }
        
        return hasPermission;
    }
    
    /**
     * 显示提示框
     */
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

