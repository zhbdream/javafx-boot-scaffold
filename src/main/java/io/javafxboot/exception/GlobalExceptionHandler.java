package io.javafxboot.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javafx.scene.control.Alert;

/**
 * 全局异常处理器（用于 JavaFX 应用）
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Component
public class GlobalExceptionHandler {
    
    /**
     * 处理业务异常
     *
     * @param e 业务异常
     * @return 错误消息
     */
    public String handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return e.getMessage();
    }
    
    /**
     * 处理系统异常
     *
     * @param e 系统异常
     * @return 错误消息
     */
    public String handleSystemException(SystemException e) {
        log.error("系统异常: {}", e.getMessage(), e);
        return "系统异常，请联系管理员";
    }
    
    /**
     * 处理运行时异常
     *
     * @param e 运行时异常
     * @return 错误消息
     */
    public String handleRuntimeException(RuntimeException e) {
        log.error("运行时异常: {}", e.getMessage(), e);
        // 如果是业务异常，直接返回消息
        if (e instanceof BusinessException) {
            return handleBusinessException((BusinessException) e);
        }
        // 如果是系统异常，返回系统异常消息
        if (e instanceof SystemException) {
            return handleSystemException((SystemException) e);
        }
        // 其他运行时异常，返回通用错误消息
        return "操作失败: " + e.getMessage();
    }
    
    /**
     * 处理所有异常
     *
     * @param e 异常
     * @return 错误消息
     */
    public String handleException(Exception e) {
        log.error("未知异常: {}", e.getMessage(), e);
        return "系统异常，请联系管理员";
    }
    
    /**
     * 显示错误提示框
     *
     * @param title 标题
     * @param message 消息
     */
    public void showErrorAlert(String title, String message) {
        javafx.application.Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    /**
     * 显示警告提示框
     *
     * @param title 标题
     * @param message 消息
     */
    public void showWarningAlert(String title, String message) {
        javafx.application.Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    /**
     * 显示信息提示框
     *
     * @param title 标题
     * @param message 消息
     */
    public void showInfoAlert(String title, String message) {
        javafx.application.Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}

