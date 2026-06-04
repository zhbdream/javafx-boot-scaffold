package io.javafxboot.ctrl;

import io.javafxboot.entity.Permission;
import io.javafxboot.exception.BusinessException;
import io.javafxboot.exception.GlobalExceptionHandler;
import io.javafxboot.service.PermissionService;
import io.javafxboot.util.DialogHelper;
import io.javafxboot.util.MainViewRefresher;
import io.javafxboot.util.PermissionTreeBuilder;
import io.javafxboot.util.ViewNavigator;
import io.javafxboot.view.MainView;
import de.felixroske.jfxsupport.FXMLController;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.stage.Window;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

@Slf4j
@FXMLController
public class PermissionManageCtrl implements Initializable {

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private GlobalExceptionHandler exceptionHandler;

    @Autowired
    private MainViewRefresher mainViewRefresher;

    @FXML
    private TreeTableView<Permission> treePermissions;
    @FXML
    private TreeTableColumn<Permission, String> colPermissionName;
    @FXML
    private TreeTableColumn<Permission, String> colPermissionCode;
    @FXML
    private TreeTableColumn<Permission, String> colPermissionType;
    @FXML
    private TreeTableColumn<Permission, String> colPath;
    @FXML
    private TreeTableColumn<Permission, String> colStatus;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colPermissionName.setCellValueFactory(param -> {
            Permission p = getPermission(param.getValue());
            return new SimpleStringProperty(p == null ? "" : p.getPermissionName());
        });
        colPermissionCode.setCellValueFactory(param -> {
            Permission p = getPermission(param.getValue());
            return new SimpleStringProperty(p == null ? "" : p.getPermissionCode());
        });
        colPermissionType.setCellValueFactory(param -> {
            Permission p = getPermission(param.getValue());
            return new SimpleStringProperty(p == null || p.getPermissionType() == null ? "" : p.getPermissionType());
        });
        colPath.setCellValueFactory(param -> {
            Permission p = getPermission(param.getValue());
            return new SimpleStringProperty(p == null || p.getPath() == null ? "" : p.getPath());
        });
        colStatus.setCellValueFactory(param -> {
            Permission p = getPermission(param.getValue());
            if (p == null || p.getStatus() == null) {
                return new SimpleStringProperty("");
            }
            return new SimpleStringProperty(p.getStatus() == 1 ? "启用" : "禁用");
        });
        loadPermissions();
    }

    public void onExpandAll() {
        expandAll(treePermissions.getRoot(), true);
    }

    public void onCollapseAll() {
        expandAll(treePermissions.getRoot(), false);
    }

    public void onRefresh() {
        loadPermissions();
    }

    public void onBack() {
        ViewNavigator.show(MainView.class);
    }

    public void onAdd() {
        Permission selected = getSelectedPermission();
        showPermissionDialog(null, selected);
    }

    public void onEdit() {
        Permission selected = getSelectedPermission();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择要编辑的权限");
            return;
        }
        showPermissionDialog(selected, null);
    }

    public void onToggleStatus() {
        Permission selected = getSelectedPermission();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择权限");
            return;
        }
        int newStatus = selected.getStatus() != null && selected.getStatus() == 1 ? 0 : 1;
        String action = newStatus == 1 ? "启用" : "禁用";
        if (!DialogHelper.showConfirm(getWindow(), "确认操作",
                "确认" + action + "权限 [" + selected.getPermissionName() + "] 吗？")) {
            return;
        }
        try {
            permissionService.updateStatus(selected.getId(), newStatus);
            loadPermissions();
            mainViewRefresher.refresh();
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
        }
    }

    public void onDelete() {
        Permission selected = getSelectedPermission();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择权限");
            return;
        }
        if (!DialogHelper.showConfirm(getWindow(), "确认删除",
                "确认删除权限 [" + selected.getPermissionName() + "] 吗？此操作不可恢复。")) {
            return;
        }
        try {
            permissionService.deletePermission(selected.getId());
            loadPermissions();
            mainViewRefresher.refresh();
            DialogHelper.showInfo(getWindow(), "成功", "权限已删除");
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
        }
    }

    private void showPermissionDialog(Permission existing, Permission defaultParent) {
        boolean isNew = existing == null;
        List<Permission> all = permissionService.listAll();
        Long defaultParentId = isNew && defaultParent != null ? defaultParent.getId() : null;
        DialogHelper.showPermissionForm(getWindow(), isNew, existing, all, defaultParentId, data -> {
            try {
                if (isNew) {
                    Permission permission = new Permission();
                    permission.setPermissionCode(data.permissionCode);
                    permission.setPermissionName(data.permissionName);
                    permission.setPermissionType(data.permissionType);
                    permission.setPath(data.path);
                    permission.setDescription(data.description);
                    permission.setSortOrder(data.sortOrder);
                    permission.setParentId(data.parentId == null ? 0L : data.parentId);
                    permissionService.createPermission(permission);
                } else {
                    Permission permission = new Permission();
                    permission.setId(existing.getId());
                    permission.setPermissionName(data.permissionName);
                    permission.setPermissionType(data.permissionType);
                    permission.setPath(data.path);
                    permission.setDescription(data.description);
                    permission.setSortOrder(data.sortOrder);
                    permission.setParentId(data.parentId == null ? 0L : data.parentId);
                    permissionService.updatePermission(permission);
                }
                loadPermissions();
                mainViewRefresher.refresh();
                DialogHelper.showInfo(getWindow(), "成功", isNew ? "权限创建成功" : "权限更新成功");
            } catch (BusinessException e) {
                DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
            }
        });
    }

    private void loadPermissions() {
        try {
            List<Permission> permissions = permissionService.listAll();
            TreeItem<Permission> root = PermissionTreeBuilder.buildRoot(permissions);
            treePermissions.setRoot(root);
            treePermissions.setShowRoot(false);
        } catch (Exception e) {
            log.error("加载权限列表失败", e);
            DialogHelper.showWarning(getWindow(), "错误", "加载权限列表失败");
        }
    }

    private Permission getSelectedPermission() {
        TreeItem<Permission> selected = treePermissions.getSelectionModel().getSelectedItem();
        return selected == null ? null : selected.getValue();
    }

    private Permission getPermission(TreeItem<Permission> item) {
        return item == null ? null : item.getValue();
    }

    private void expandAll(TreeItem<Permission> item, boolean expanded) {
        if (item == null) {
            return;
        }
        item.setExpanded(expanded);
        for (TreeItem<Permission> child : item.getChildren()) {
            expandAll(child, expanded);
        }
    }

    private Window getWindow() {
        return treePermissions.getScene() != null ? treePermissions.getScene().getWindow() : null;
    }
}
