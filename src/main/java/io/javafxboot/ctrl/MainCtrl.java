package io.javafxboot.ctrl;

import cn.hutool.core.date.DateUtil;
import io.javafxboot.config.PermissionInterceptor;
import io.javafxboot.entity.User;
import io.javafxboot.service.SeleniumService;
import de.felixroske.jfxsupport.FXMLController;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * 主界面控制器
 *
 * @author westinyang
 * @date 2019/4/23 2:01
 */
@Slf4j
@FXMLController
public class MainCtrl implements Initializable {

    @Autowired
    private PermissionInterceptor permissionInterceptor;
    
    @Autowired
    private SeleniumService seleniumService;

    // 主容器
    public BorderPane rootPane;
    
    public Label lblUserInfo;
    public Button btnAlert, btnChooseFile, btnSeleniumTest;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.info("initialize: {}", location.getPath());
        
        // 显示当前用户信息
        updateUserInfo();
    }
    
    /**
     * 更新用户信息显示
     */
    private void updateUserInfo() {
        User user = LoginCtrl.getCurrentUser();
        if (user != null) {
            lblUserInfo.setText("当前用户：" + user.getUsername() + " (" + user.getNickname() + ")");
        } else {
            // 如果未启用登录验证，显示默认信息
            lblUserInfo.setText("当前用户：游客模式（登录验证已禁用）");
        }
    }

    /**
     * 弹出框按钮单击事件
     * @param actionEvent
     */
    public void onBtnAlertClick(ActionEvent actionEvent) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText("当前时间：" + DateUtil.now());
        alert.show();
    }

    /**
     * 选择文件按钮单机事件
     * @param actionEvent
     */
    public void onBtnChooseFileClick(ActionEvent actionEvent) {
        Window window = rootPane.getScene().getWindow();
        FileChooser fileChooser = new FileChooser();
        // 文件类型过滤器
        /*FileChooser.ExtensionFilter filter = new FileChooser.ExtensionFilter("Excel files (*.xls, *.xlsx)", "*.xls", "*.xlsx");
        fileChooser.getExtensionFilters().add(filter);*/
        // ...
        File file = fileChooser.showOpenDialog(window);
        String fileAbsolutePath = file == null ? "" : file.getAbsolutePath();

        if (file != null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("文件路径：" + fileAbsolutePath);
            alert.show();
        }
    }
    
    /**
     * Selenium 运行脚本菜单点击事件
     */
    public void onSeleniumRunClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("SELENIUM_RUN")) {
            return;
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Selenium运行脚本");
        alert.setContentText("Selenium脚本运行功能（待实现）");
        alert.show();
    }
    
    /**
     * Selenium 测试按钮点击事件
     */
    public void onSeleniumTestClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("SELENIUM_RUN")) {
            return;
        }
        
        try {
            // 示例：打开百度并搜索
            seleniumService.openUrl("https://www.baidu.com");
            Thread.sleep(2000);
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Selenium测试");
            alert.setContentText("已打开百度首页，页面标题：" + seleniumService.getTitle());
            alert.show();
        } catch (Exception e) {
            log.error("Selenium测试失败", e);
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("错误");
            alert.setContentText("Selenium测试失败：" + e.getMessage());
            alert.show();
        }
    }
    
    /**
     * 用户管理菜单点击
     */
    public void onUserManageClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("USER_MANAGE")) {
            return;
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText("用户管理功能（待实现）");
        alert.show();
    }
    
    /**
     * 角色管理菜单点击
     */
    public void onRoleManageClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("ROLE_MANAGE")) {
            return;
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText("角色管理功能（待实现）");
        alert.show();
    }
    
    /**
     * 权限管理菜单点击
     */
    public void onPermissionManageClick(ActionEvent actionEvent) {
        if (!permissionInterceptor.checkPermission("PERMISSION_MANAGE")) {
            return;
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText("权限管理功能（待实现）");
        alert.show();
    }
    
    /**
     * 退出登录
     */
    public void onLogoutClick(ActionEvent actionEvent) {
        LoginCtrl.logout();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText("已退出登录");
        alert.showAndWait();
        
        // TODO: 切换回登录界面
        Platform.exit();
    }
}
