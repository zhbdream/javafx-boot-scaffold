package io.javafxboot.ctrl;

import io.javafxboot.config.SessionManager;
import io.javafxboot.config.UserContext;
import io.javafxboot.entity.User;
import io.javafxboot.exception.BusinessException;
import io.javafxboot.exception.GlobalExceptionHandler;
import io.javafxboot.service.UserService;
import io.javafxboot.util.NetworkUtil;
import io.javafxboot.util.ViewNavigator;
import io.javafxboot.view.MainView;
import de.felixroske.jfxsupport.FXMLController;
import javafx.application.Platform;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;

import java.net.URL;
import java.util.Arrays;
import java.util.ResourceBundle;

/**
 * 登录控制器
 */
@Slf4j
@FXMLController
public class LoginCtrl implements Initializable {

    @Autowired
    private UserService userService;

    @Autowired
    private SessionManager sessionManager;

    @Autowired
    private UserContext userContext;

    @Autowired
    private GlobalExceptionHandler exceptionHandler;

    @Autowired
    private Environment environment;

    public AnchorPane rootPane;
    public TextField txtUsername;
    public PasswordField txtPassword;
    public CheckBox chkRemember;
    public Hyperlink linkForgot;
    public Button btnLogin;
    public Label lblMessage;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (isDevProfile()) {
            txtUsername.setText("admin");
            txtPassword.setText("admin123");
        }
        txtPassword.setOnAction(e -> onLoginClick());
    }

    private boolean isDevProfile() {
        return Arrays.asList(environment.getActiveProfiles()).contains("dev");
    }

    public void onLoginClick() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showMessage("请输入用户名和密码", true);
            return;
        }

        btnLogin.setDisable(true);
        lblMessage.setVisible(false);

        try {
            User user = userService.login(username, password);
            String ip = NetworkUtil.getLocalIp();
            userService.updateLastLoginInfo(user.getId(), ip);

            String token = sessionManager.createSession(user);
            userContext.setSession(user, token);

            log.info("用户 {} 登录成功", username);
            showMessage("登录成功，正在跳转...", false);

            new Thread(() -> {
                try {
                    Thread.sleep(500);
                    Platform.runLater(() -> ViewNavigator.show(MainView.class));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    Platform.runLater(() -> showMessage("切换界面被中断", true));
                }
            }).start();

        } catch (BusinessException e) {
            log.warn("登录失败: {}", e.getMessage());
            showMessage(exceptionHandler.handleBusinessException(e), true);
        } catch (Exception e) {
            log.error("登录失败", e);
            showMessage(exceptionHandler.handleException(e), true);
        } finally {
            btnLogin.setDisable(false);
        }
    }

    private void showMessage(String message, boolean isError) {
        lblMessage.setText(message);
        lblMessage.setVisible(true);
        lblMessage.setManaged(true);
        lblMessage.getStyleClass().removeAll("login-message-error", "login-message-success");
        lblMessage.getStyleClass().add(isError ? "login-message-error" : "login-message-success");
    }
}
