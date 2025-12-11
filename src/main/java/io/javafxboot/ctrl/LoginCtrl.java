package io.javafxboot.ctrl;

import io.javafxboot.config.SessionManager;
import io.javafxboot.entity.User;
import io.javafxboot.exception.BusinessException;
import io.javafxboot.exception.GlobalExceptionHandler;
import io.javafxboot.service.UserService;
import io.javafxboot.util.NetworkUtil;
import io.javafxboot.view.MainView;
import de.felixroske.jfxsupport.FXMLController;
import javafx.application.Platform;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * 登录控制器
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@FXMLController
public class LoginCtrl implements Initializable {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private SessionManager sessionManager;
    
    @Autowired
    private GlobalExceptionHandler exceptionHandler;
    
    public AnchorPane rootPane;
    public TextField txtUsername;
    public PasswordField txtPassword;
    public CheckBox chkRemember;
    public Hyperlink linkForgot;
    public Button btnLogin;
    public Label lblMessage;
    
    // 当前登录用户（登录成功后保存）
    private static User currentUser;
    private static String currentToken;
    
    /**
     * 设置游客用户（当登录验证禁用时使用）
     */
    public static void setGuestUser(User guestUser) {
        currentUser = guestUser;
        currentToken = "guest-token";
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // 设置默认用户名（开发环境）
        txtUsername.setText("admin");
        txtPassword.setText("admin123");
        
        // 回车键登录
        txtPassword.setOnAction(e -> onLoginClick());
    }
    
    /**
     * 登录按钮点击事件
     */
    public void onLoginClick() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            showMessage("请输入用户名和密码", true);
            return;
        }
        
        // 禁用登录按钮，防止重复点击
        btnLogin.setDisable(true);
        lblMessage.setVisible(false);
        
        try {
            // 执行登录
            User user = userService.login(username, password);
            
            // 更新最后登录信息
            String ip = NetworkUtil.getLocalIp();
            userService.updateLastLoginInfo(user.getId(), ip);
            
            // 创建 Session
            String token = sessionManager.createSession(user);
            currentUser = user;
            currentToken = token;
            
            log.info("用户 {} 登录成功", username);
            
            // 切换到主界面
            Platform.runLater(() -> {
                try {
                    showMessage("登录成功，正在跳转...", false);
                    
                    // 延迟一下，让用户看到成功消息
                    new Thread(() -> {
                        try {
                            Thread.sleep(500); // 延迟500ms
                            Platform.runLater(() -> {
                                try {
                                    // 使用 springboot-javafx-support 的静态方法切换视图
                                    de.felixroske.jfxsupport.AbstractJavaFxApplicationSupport.showView(MainView.class);
                                    log.info("成功切换到主界面");
                                } catch (Exception e) {
                                    log.error("使用框架方法切换失败，尝试备用方案", e);
                                    // 备用方案：直接创建新的 Stage
                                    try {
                                        javafx.stage.Stage currentStage = (javafx.stage.Stage) rootPane.getScene().getWindow();
                                        javafx.stage.Stage mainStage = new javafx.stage.Stage();
                                        MainView mainView = new MainView();
                                        mainStage.setScene(new javafx.scene.Scene(mainView.getView()));
                                        mainStage.setTitle("系统管理平台");
                                        mainStage.show();
                                        currentStage.close();
                                        log.info("使用备用方案成功切换到主界面");
                                    } catch (Exception ex) {
                                        log.error("备用方案也失败", ex);
                                        showMessage("登录成功，但切换界面失败: " + ex.getMessage(), true);
                                    }
                                }
                            });
                        } catch (Exception e) {
                            log.error("切换界面失败", e);
                            Platform.runLater(() -> {
                                showMessage("登录成功，但切换界面失败: " + e.getMessage(), true);
                            });
                        }
                    }).start();
                    
                } catch (Exception e) {
                    log.error("切换界面失败", e);
                    showMessage("登录成功，但切换界面失败: " + e.getMessage(), true);
                }
            });
            
        } catch (BusinessException e) {
            log.error("登录失败: {}", e.getMessage());
            String errorMsg = exceptionHandler.handleBusinessException(e);
            showMessage(errorMsg, true);
        } catch (Exception e) {
            log.error("登录失败", e);
            String errorMsg = exceptionHandler.handleException(e);
            showMessage(errorMsg, true);
        } finally {
            btnLogin.setDisable(false);
        }
    }
    
    /**
     * 显示消息
     */
    private void showMessage(String message, boolean isError) {
        lblMessage.setText(message);
        lblMessage.setVisible(true);
        if (isError) {
            lblMessage.setStyle("-fx-text-fill: #ff0000;");
        } else {
            lblMessage.setStyle("-fx-text-fill: #00aa00;");
        }
    }
    
    /**
     * 获取当前登录用户
     */
    public static User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * 获取当前 Token
     */
    public static String getCurrentToken() {
        return currentToken;
    }
    
    /**
     * 退出登录
     */
    public static void logout() {
        if (currentToken != null) {
            // SessionManager 需要通过 Spring 容器获取，这里简化处理
            currentUser = null;
            currentToken = null;
        }
    }
}

