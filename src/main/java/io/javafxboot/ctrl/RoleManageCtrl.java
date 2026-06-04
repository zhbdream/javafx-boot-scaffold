package io.javafxboot.ctrl;

import io.javafxboot.entity.Role;
import io.javafxboot.exception.BusinessException;
import io.javafxboot.exception.GlobalExceptionHandler;
import io.javafxboot.service.PermissionService;
import io.javafxboot.service.RoleService;
import io.javafxboot.util.DialogHelper;
import io.javafxboot.util.MainViewRefresher;
import io.javafxboot.util.ViewNavigator;
import io.javafxboot.view.MainView;
import de.felixroske.jfxsupport.FXMLController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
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
public class RoleManageCtrl implements Initializable {

    @Autowired
    private RoleService roleService;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private GlobalExceptionHandler exceptionHandler;

    @Autowired
    private MainViewRefresher mainViewRefresher;

    @FXML
    private TableView<Role> tblRoles;
    @FXML
    private TableColumn<Role, String> colRoleCode;
    @FXML
    private TableColumn<Role, String> colRoleName;
    @FXML
    private TableColumn<Role, String> colDescription;
    @FXML
    private TableColumn<Role, String> colStatus;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colRoleCode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRoleCode()));
        colRoleName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRoleName()));
        colDescription.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getDescription() == null ? "" : data.getValue().getDescription()));
        colStatus.setCellValueFactory(data -> {
            Integer status = data.getValue().getStatus();
            return new SimpleStringProperty(status != null && status == 1 ? "启用" : "禁用");
        });
        loadRoles();
    }

    public void onRefresh() {
        loadRoles();
    }

    public void onBack() {
        ViewNavigator.show(MainView.class);
    }

    public void onAdd() {
        showRoleDialog(null);
    }

    public void onEdit() {
        Role selected = tblRoles.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择要编辑的角色");
            return;
        }
        showRoleDialog(selected);
    }

    public void onToggleStatus() {
        Role selected = tblRoles.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择角色");
            return;
        }
        int newStatus = selected.getStatus() != null && selected.getStatus() == 1 ? 0 : 1;
        String action = newStatus == 1 ? "启用" : "禁用";
        if (!DialogHelper.showConfirm(getWindow(), "确认操作",
                "确认" + action + "角色 [" + selected.getRoleName() + "] 吗？")) {
            return;
        }
        try {
            roleService.updateStatus(selected.getId(), newStatus);
            loadRoles();
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
        }
    }

    public void onDelete() {
        Role selected = tblRoles.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择角色");
            return;
        }
        if (!DialogHelper.showConfirm(getWindow(), "确认删除",
                "确认删除角色 [" + selected.getRoleName() + "] 吗？此操作不可恢复。")) {
            return;
        }
        try {
            roleService.deleteRole(selected.getId());
            loadRoles();
            DialogHelper.showInfo(getWindow(), "成功", "角色已删除");
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
        }
    }

    public void onAssignPermissions() {
        Role selected = tblRoles.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择角色");
            return;
        }
        List<DialogHelper.SelectItem> items = permissionService.listAll().stream()
                .map(p -> new DialogHelper.SelectItem(p.getId(), p.getPermissionName() + " (" + p.getPermissionCode() + ")"))
                .collect(Collectors.toList());
        List<Long> currentIds = roleService.getPermissionIdsByRoleId(selected.getId());
        Optional<List<Long>> result = DialogHelper.showMultiSelect(getWindow(),
                "分配权限", "为角色 " + selected.getRoleName() + " 选择权限", items, currentIds);
        if (!result.isPresent()) {
            return;
        }
        try {
            roleService.assignPermissions(selected.getId(), result.get());
            mainViewRefresher.refreshIfCurrentUserHasRole(selected.getId());
            DialogHelper.showInfo(getWindow(), "成功", "权限分配已保存");
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
        }
    }

    private void showRoleDialog(Role existing) {
        boolean isNew = existing == null;
        DialogHelper.showRoleForm(getWindow(), isNew, existing, data -> {
            try {
                if (isNew) {
                    Role role = new Role();
                    role.setRoleCode(data.roleCode);
                    role.setRoleName(data.roleName);
                    role.setDescription(data.description);
                    roleService.createRole(role);
                } else {
                    Role role = new Role();
                    role.setId(existing.getId());
                    role.setRoleName(data.roleName);
                    role.setDescription(data.description);
                    roleService.updateRole(role);
                }
                loadRoles();
                DialogHelper.showInfo(getWindow(), "成功", isNew ? "角色创建成功" : "角色更新成功");
            } catch (BusinessException e) {
                DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
            }
        });
    }

    private void loadRoles() {
        try {
            tblRoles.setItems(FXCollections.observableArrayList(roleService.listAll()));
        } catch (Exception e) {
            log.error("加载角色列表失败", e);
            DialogHelper.showWarning(getWindow(), "错误", "加载角色列表失败");
        }
    }

    private Window getWindow() {
        return tblRoles.getScene() != null ? tblRoles.getScene().getWindow() : null;
    }
}
