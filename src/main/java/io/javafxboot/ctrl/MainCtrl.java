package io.javafxboot.ctrl;

import cn.hutool.core.date.DateUtil;
import io.javafxboot.config.theme.ThemeManager;
import io.javafxboot.config.PermissionInterceptor;
import io.javafxboot.config.SessionManager;
import io.javafxboot.config.UserContext;
import io.javafxboot.entity.User;
import io.javafxboot.service.SeleniumService;
import io.javafxboot.util.DialogHelper;
import io.javafxboot.util.ViewNavigator;
import io.javafxboot.view.CodegenView;
import io.javafxboot.view.DbBrowserView;
import io.javafxboot.view.LoginView;
import io.javafxboot.view.OperateLogManageView;
import io.javafxboot.view.PermissionManageView;
import io.javafxboot.view.RoleManageView;
import io.javafxboot.view.ThemeSettingsView;
import io.javafxboot.view.SshOpsView;
import io.javafxboot.view.ToolboxView;
import io.javafxboot.view.UserManageView;
import de.felixroske.jfxsupport.FXMLController;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.File;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

@Slf4j
@FXMLController
public class MainCtrl implements Initializable {

    @Autowired
    private PermissionInterceptor permissionInterceptor;

    @Autowired(required = false)
    private SeleniumService seleniumService;

    @Autowired
    private SessionManager sessionManager;

    @Autowired
    private UserContext userContext;

    @Autowired
    private ThemeManager themeManager;

    public BorderPane rootPane;

    public Label lblUserInfo;
    public Button btnAlert, btnChooseFile, btnSeleniumTest;

    @FXML
    private MenuItem menuUserManage;
    @FXML
    private MenuItem menuRoleManage;
    @FXML
    private MenuItem menuPermissionManage;
    @FXML
    private MenuItem menuOperateLog;
    @FXML
    private Menu menuDevTools;
    @FXML
    private MenuItem menuCodegen;
    @FXML
    private MenuItem menuDbBrowser;
    @FXML
    private Menu menuToolbox;
    @FXML
    private MenuItem menuToolboxOpen;
    @FXML
    private Menu menuSelenium;
    @FXML
    private MenuItem menuSeleniumRun;
    @FXML
    private MenuItem menuSeleniumTest;
    @FXML
    private Menu menuOps;
    @FXML
    private MenuItem menuSshOps;
    @FXML
    private VBox cardUserManage;
    @FXML
    private VBox cardOperateLog;
    @FXML
    private VBox cardSelenium;
    @FXML
    private VBox cardFileTool;
    @FXML
    private VBox cardDbBrowser;
    @FXML
    private VBox cardToolbox;
    @FXML
    private VBox cardSshOps;
    @FXML
    private Button btnOperateLog;
    @FXML
    private Button btnThemeToggle;
    @FXML
    private Button btnThemeSettings;
    @FXML
    private VBox cardTheme;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.info("initialize: {}", location.getPath());
        refreshUi();
    }

    public void refreshUi() {
        updateUserInfo();
        updateThemeControls();
        applyPermissionVisibility();
    }

    private void updateThemeControls() {
        if (themeManager == null) {
            return;
        }
        if (btnThemeToggle != null) {
            btnThemeToggle.setText(themeManager.getToggleActionLabel());
        }
    }

    private void updateUserInfo() {
        User user = userContext.getCurrentUser();
        if (user != null) {
            lblUserInfo.setText("👤 " + user.getUsername() + " · " + user.getNickname());
        } else {
            lblUserInfo.setText("👤 游客模式");
        }
    }

    private void applyPermissionVisibility() {
        setMenuItemVisible(menuUserManage, "USER_MANAGE");
        setMenuItemVisible(menuRoleManage, "ROLE_MANAGE");
        setMenuItemVisible(menuPermissionManage, "PERMISSION_MANAGE");
        setMenuItemVisible(menuOperateLog, "OPERATE_LOG");
        setMenuItemVisible(menuCodegen, "CODE_GEN");
        setMenuItemVisible(menuDbBrowser, "DB_BROWSER");
        setMenuItemVisible(menuToolboxOpen, "TOOLBOX");
        setMenuItemVisible(menuSshOps, "SSH_OPS");
        if (menuToolbox != null) {
            menuToolbox.setVisible(permissionInterceptor.hasPermission("TOOLBOX"));
        }
        if (menuOps != null) {
            menuOps.setVisible(permissionInterceptor.hasPermission("SSH_OPS"));
        }
        if (menuDevTools != null) {
            menuDevTools.setVisible(permissionInterceptor.hasPermission("CODE_GEN")
                    || permissionInterceptor.hasPermission("DB_BROWSER"));
        }

        boolean seleniumVisible = permissionInterceptor.hasPermission("SELENIUM_RUN");
        if (menuSelenium != null) {
            menuSelenium.setVisible(seleniumVisible);
        }
        setMenuItemVisible(menuSeleniumRun, "SELENIUM_RUN");
        setMenuItemVisible(menuSeleniumTest, "SELENIUM_RUN");

        setNodeVisible(cardUserManage, "USER_MANAGE");
        setNodeVisible(cardOperateLog, "OPERATE_LOG");
        setNodeVisible(cardSelenium, "SELENIUM_RUN");
        setNodeVisible(cardFileTool, true);
        setNodeVisible(cardDbBrowser, "DB_BROWSER");
        setNodeVisible(cardToolbox, "TOOLBOX");
        setNodeVisible(cardSshOps, "SSH_OPS");

        if (btnOperateLog != null) {
            boolean showLog = permissionInterceptor.hasPermission("OPERATE_LOG");
            btnOperateLog.setVisible(showLog);
            btnOperateLog.setManaged(showLog);
        }
        if (btnSeleniumTest != null) {
            boolean show = permissionInterceptor.hasPermission("SELENIUM_RUN");
            btnSeleniumTest.setVisible(show);
            btnSeleniumTest.setManaged(show);
        }
    }

    private void setMenuItemVisible(MenuItem item, String permissionCode) {
        if (item == null) {
            return;
        }
        item.setVisible(permissionInterceptor.hasPermission(permissionCode));
    }

    private void setNodeVisible(javafx.scene.Node node, boolean visible) {
        if (node == null) {
            return;
        }
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private void setNodeVisible(javafx.scene.Node node, String permissionCode) {
        setNodeVisible(node, permissionInterceptor.hasPermission(permissionCode));
    }

    public void onUserManageCardClick(MouseEvent event) {
        onUserManageClick(null);
    }

    public void onOperateLogCardClick(MouseEvent event) {
        onOperateLogClick(null);
    }

    public void onSeleniumTestCardClick(MouseEvent event) {
        onSeleniumTestClick(null);
    }

    public void onChooseFileCardClick(MouseEvent event) {
        onBtnChooseFileClick(null);
    }

    public void onBtnAlertClick(ActionEvent actionEvent) {
        DialogHelper.showInfo(getWindow(), "系统时间", "当前时间：" + DateUtil.now());
    }

    public void onBtnChooseFileClick(ActionEvent actionEvent) {
        FileChooser fileChooser = new FileChooser();
        File file = fileChooser.showOpenDialog(getWindow());
        if (file != null) {
            DialogHelper.showInfo(getWindow(), "文件已选择", "文件路径：" + file.getAbsolutePath());
        }
    }

    public void onSeleniumRunClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("SELENIUM_RUN")) {
            return;
        }
        if (seleniumService == null) {
            DialogHelper.showWarning(getWindow(), "Selenium未启用",
                    "请在 application.yml 中设置 selenium.enabled=true 后重启应用");
            return;
        }
        Optional<String> url = DialogHelper.showSeleniumUrlInput(getWindow(), "https://www.baidu.com");
        if (!url.isPresent()) {
            return;
        }
        runSeleniumTask(url.get(), "Selenium 脚本");
    }

    public void onSeleniumTestClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("SELENIUM_RUN")) {
            return;
        }
        if (seleniumService == null) {
            DialogHelper.showWarning(getWindow(), "Selenium未启用",
                    "请在 application.yml 中设置 selenium.enabled=true 后重启应用");
            return;
        }
        runSeleniumTask("https://www.baidu.com", "Selenium 测试");
    }

    private void runSeleniumTask(String url, String taskTitle) {
        if (btnSeleniumTest != null) {
            btnSeleniumTest.setDisable(true);
        }
        Task<String> task = new Task<String>() {
            @Override
            protected String call() throws Exception {
                seleniumService.openUrl(url);
                Thread.sleep(2000);
                return seleniumService.getTitle();
            }
        };

        task.setOnSucceeded(e -> {
            if (btnSeleniumTest != null) {
                btnSeleniumTest.setDisable(false);
            }
            DialogHelper.showInfo(getWindow(), taskTitle,
                    "已打开：" + url + "\n页面标题：" + task.getValue());
        });

        task.setOnFailed(e -> {
            if (btnSeleniumTest != null) {
                btnSeleniumTest.setDisable(false);
            }
            log.error("{}失败", taskTitle, task.getException());
            DialogHelper.showWarning(getWindow(), "错误",
                    taskTitle + "失败：" + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    public void onUserManageClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("USER_MANAGE")) {
            return;
        }
        ViewNavigator.show(UserManageView.class);
    }

    public void onRoleManageClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("ROLE_MANAGE")) {
            return;
        }
        ViewNavigator.show(RoleManageView.class);
    }

    public void onPermissionManageClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("PERMISSION_MANAGE")) {
            return;
        }
        ViewNavigator.show(PermissionManageView.class);
    }

    public void onOperateLogClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("OPERATE_LOG")) {
            return;
        }
        ViewNavigator.show(OperateLogManageView.class);
    }

    public void onCodegenClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("CODE_GEN")) {
            return;
        }
        ViewNavigator.show(CodegenView.class);
    }

    public void onDbBrowserClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("DB_BROWSER")) {
            return;
        }
        ViewNavigator.show(DbBrowserView.class);
    }

    public void onDbBrowserCardClick(MouseEvent event) {
        onDbBrowserClick(null);
    }

    public void onToolboxClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("TOOLBOX")) {
            return;
        }
        ViewNavigator.show(ToolboxView.class);
    }

    public void onToolboxCardClick(MouseEvent event) {
        onToolboxClick(null);
    }

    public void onSshOpsClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("SSH_OPS")) {
            return;
        }
        ViewNavigator.show(SshOpsView.class);
    }

    public void onSshOpsCardClick(MouseEvent event) {
        onSshOpsClick(null);
    }

    public void onThemeSettingsClick(ActionEvent actionEvent) {
        ViewNavigator.show(ThemeSettingsView.class);
    }

    public void onThemeCardClick(MouseEvent event) {
        onThemeSettingsClick(null);
    }

    public void onThemeToggleClick(ActionEvent actionEvent) {
        themeManager.toggleDarkLight();
        if (rootPane != null && rootPane.getScene() != null) {
            themeManager.applyToScene(rootPane.getScene());
        }
        updateThemeControls();
    }

    public void onAboutClick(ActionEvent actionEvent) {
        DialogHelper.showInfo(getWindow(), "关于",
                "JavaFX Boot Scaffold v1.0.0\n\n"
                        + "Java 8 + Spring Boot 2.7 + JavaFX 8\n"
                        + "集成 RBAC、操作日志、Selenium 自动化\n\n"
                        + "Gitee: zhbdream/javafx-boot-scaffold");
    }

    public void onLogoutClick(ActionEvent actionEvent) {
        String token = userContext.getCurrentToken();
        if (token != null && !"guest-token".equals(token)) {
            sessionManager.removeSession(token);
        }
        userContext.clear();
        ViewNavigator.show(LoginView.class);
    }

    private Window getWindow() {
        return rootPane != null && rootPane.getScene() != null ? rootPane.getScene().getWindow() : null;
    }
}
