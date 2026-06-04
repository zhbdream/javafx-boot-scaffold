package io.javafxboot.ctrl;

import io.javafxboot.entity.User;
import io.javafxboot.exception.BusinessException;
import io.javafxboot.exception.GlobalExceptionHandler;
import io.javafxboot.service.RoleService;
import io.javafxboot.service.UserService;
import io.javafxboot.util.DateUtil;
import io.javafxboot.util.DialogHelper;
import io.javafxboot.util.MainViewRefresher;
import io.javafxboot.util.ViewNavigator;
import io.javafxboot.view.MainView;
import de.felixroske.jfxsupport.FXMLController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Window;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Slf4j
@FXMLController
public class UserManageCtrl implements Initializable {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private GlobalExceptionHandler exceptionHandler;

    @Autowired
    private MainViewRefresher mainViewRefresher;

    @FXML
    private TextField txtKeyword;
    @FXML
    private TableView<User> tblUsers;
    @FXML
    private TableColumn<User, String> colUsername;
    @FXML
    private TableColumn<User, String> colNickname;
    @FXML
    private TableColumn<User, String> colEmail;
    @FXML
    private TableColumn<User, String> colPhone;
    @FXML
    private TableColumn<User, String> colStatus;
    @FXML
    private TableColumn<User, String> colLastLogin;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colUsername.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUsername()));
        colNickname.setCellValueFactory(data -> new SimpleStringProperty(nullToEmpty(data.getValue().getNickname())));
        colEmail.setCellValueFactory(data -> new SimpleStringProperty(nullToEmpty(data.getValue().getEmail())));
        colPhone.setCellValueFactory(data -> new SimpleStringProperty(nullToEmpty(data.getValue().getPhone())));
        colStatus.setCellValueFactory(data -> {
            Integer status = data.getValue().getStatus();
            return new SimpleStringProperty(status != null && status == 1 ? "启用" : "禁用");
        });
        colLastLogin.setCellValueFactory(data -> {
            if (data.getValue().getLastLoginTime() == null) {
                return new SimpleStringProperty("-");
            }
            return new SimpleStringProperty(DateUtil.format(data.getValue().getLastLoginTime()));
        });
        loadUsers();
    }

    public void onSearch() {
        loadUsers();
    }

    public void onRefresh() {
        txtKeyword.clear();
        loadUsers();
    }

    public void onBack() {
        ViewNavigator.show(MainView.class);
    }

    public void onAdd() {
        showUserDialog(null);
    }

    public void onEdit() {
        User selected = tblUsers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择要编辑的用户");
            return;
        }
        showUserDialog(selected);
    }

    public void onToggleStatus() {
        User selected = tblUsers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择用户");
            return;
        }
        int newStatus = selected.getStatus() != null && selected.getStatus() == 1 ? 0 : 1;
        String action = newStatus == 1 ? "启用" : "禁用";
        if (!DialogHelper.showConfirm(getWindow(), "确认操作",
                "确认" + action + "用户 [" + selected.getUsername() + "] 吗？")) {
            return;
        }
        try {
            userService.updateStatus(selected.getId(), newStatus);
            loadUsers();
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
        }
    }

    public void onResetPassword() {
        User selected = tblUsers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择用户");
            return;
        }
        Optional<String> newPassword = DialogHelper.showPasswordInput(getWindow(),
                "重置密码", "为用户 " + selected.getUsername() + " 设置新密码", selected.getUsername());
        if (!newPassword.isPresent()) {
            return;
        }
        try {
            userService.resetPassword(selected.getId(), newPassword.get());
            DialogHelper.showInfo(getWindow(), "成功", "密码已重置");
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
        }
    }

    public void onAssignRoles() {
        User selected = tblUsers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择用户");
            return;
        }
        List<DialogHelper.SelectItem> items = roleService.listAll().stream()
                .map(r -> new DialogHelper.SelectItem(r.getId(), r.getRoleName() + " (" + r.getRoleCode() + ")"))
                .collect(Collectors.toList());
        List<Long> currentIds = userService.getUserRoleIds(selected.getId());
        Optional<List<Long>> result = DialogHelper.showMultiSelect(getWindow(),
                "分配角色", "为用户 " + selected.getUsername() + " 选择角色", items, currentIds);
        if (!result.isPresent()) {
            return;
        }
        try {
            userService.assignRoles(selected.getId(), result.get());
            mainViewRefresher.refreshIfCurrentUserAffected(selected.getId());
            DialogHelper.showInfo(getWindow(), "成功", "角色分配已保存");
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
        }
    }

    private void loadUsers() {
        try {
            String keyword = txtKeyword.getText() == null ? "" : txtKeyword.getText().trim();
            tblUsers.setItems(FXCollections.observableArrayList(userService.listUsers(keyword)));
        } catch (Exception e) {
            log.error("加载用户列表失败", e);
            DialogHelper.showWarning(getWindow(), "错误", "加载用户列表失败");
        }
    }

    private void showUserDialog(User existing) {
        boolean isNew = existing == null;
        DialogHelper.showUserForm(getWindow(), isNew, existing, data -> {
            try {
                if (isNew) {
                    User user = new User();
                    user.setUsername(data.username);
                    user.setNickname(data.nickname);
                    user.setEmail(data.email);
                    user.setPhone(data.phone);
                    userService.createUser(user, data.password);
                } else {
                    User user = new User();
                    user.setId(existing.getId());
                    user.setNickname(data.nickname);
                    user.setEmail(data.email);
                    user.setPhone(data.phone);
                    userService.updateUser(user);
                }
                loadUsers();
                DialogHelper.showInfo(getWindow(), "成功", isNew ? "用户创建成功" : "用户更新成功");
            } catch (BusinessException e) {
                DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
            }
        });
    }

    private Window getWindow() {
        return tblUsers.getScene() != null ? tblUsers.getScene().getWindow() : null;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
