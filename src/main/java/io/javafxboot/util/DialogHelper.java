package io.javafxboot.util;

import io.javafxboot.config.theme.ThemeManager;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * 深色主题弹窗工具
 */
public final class DialogHelper {

    private static final String DIALOG_CSS = "/css/dialog.css";

    private DialogHelper() {
    }

    public static void showInfo(Window owner, String title, String message) {
        showAlert(owner, title, message, Alert.AlertType.INFORMATION);
    }

    public static void showWarning(Window owner, String title, String message) {
        showAlert(owner, title, message, Alert.AlertType.WARNING);
    }

    public static boolean showConfirm(Window owner, String title, String message) {
        Alert alert = createAlert(owner, title, message, Alert.AlertType.CONFIRMATION);
        return alert.showAndWait().filter(r -> r == ButtonType.OK).isPresent();
    }

    public static Optional<String> showPasswordInput(Window owner, String title, String subtitle, String username) {
        PasswordField password = new PasswordField();
        password.setPromptText("请输入新密码");

        TextField userField = new TextField(username);
        userField.setEditable(false);
        userField.setDisable(true);

        VBox body = buildFormBody();
        body.getChildren().addAll(
                fieldBlock("目标用户", userField),
                fieldBlock("新密码", password)
        );

        Optional<Boolean> saved = showCustomForm(owner, title, subtitle, body, () -> {
            if (password.getText() == null || password.getText().trim().isEmpty()) {
                showWarning(owner, "提示", "密码不能为空");
                return false;
            }
            return true;
        });

        if (saved.isPresent() && saved.get()) {
            return Optional.of(password.getText().trim());
        }
        return Optional.empty();
    }

    public static void showUserForm(Window owner, boolean isNew, io.javafxboot.entity.User existing,
                                    Consumer<UserFormData> onSave) {
        TextField username = new TextField(isNew ? "" : existing.getUsername());
        username.setDisable(!isNew);
        TextField nickname = new TextField(isNew ? "" : nullToEmpty(existing.getNickname()));
        TextField email = new TextField(isNew ? "" : nullToEmpty(existing.getEmail()));
        TextField phone = new TextField(isNew ? "" : nullToEmpty(existing.getPhone()));
        PasswordField password = new PasswordField();
        password.setPromptText(isNew ? "必填" : "留空则不修改");

        VBox body = buildFormBody();
        body.getChildren().add(fieldBlock("用户名", username));
        body.getChildren().add(fieldBlock("昵称", nickname));
        body.getChildren().add(fieldBlock("邮箱", email));
        body.getChildren().add(fieldBlock("手机", phone));
        if (isNew) {
            body.getChildren().add(fieldBlock("密码", password));
        }

        String title = isNew ? "新增用户" : "编辑用户";
        String subtitle = isNew ? "创建一个新的系统账号"
                : "修改用户 " + existing.getUsername() + " 的基本信息";

        Optional<Boolean> saved = showCustomForm(owner, title, subtitle, body, () -> {
            if (username.getText().trim().isEmpty()) {
                showWarning(owner, "提示", "用户名不能为空");
                return false;
            }
            if (isNew && password.getText().trim().isEmpty()) {
                showWarning(owner, "提示", "密码不能为空");
                return false;
            }
            return true;
        });

        if (saved.isPresent() && saved.get()) {
            UserFormData data = new UserFormData();
            data.username = username.getText().trim();
            data.nickname = nickname.getText().trim();
            data.email = email.getText().trim();
            data.phone = phone.getText().trim();
            data.password = password.getText();
            onSave.accept(data);
        }
    }

    public static class UserFormData {
        public String username;
        public String nickname;
        public String email;
        public String phone;
        public String password;
    }

    public static class RoleFormData {
        public String roleCode;
        public String roleName;
        public String description;
    }

    public static class PermissionFormData {
        public String permissionCode;
        public String permissionName;
        public String permissionType;
        public String path;
        public String description;
        public Integer sortOrder;
        public Long parentId;
    }

    public static class SelectItem {
        public final Long id;
        public final String label;

        public SelectItem(Long id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public static void showRoleForm(Window owner, boolean isNew, io.javafxboot.entity.Role existing,
                                    Consumer<RoleFormData> onSave) {
        TextField roleCode = new TextField(isNew ? "" : existing.getRoleCode());
        roleCode.setDisable(!isNew);
        TextField roleName = new TextField(isNew ? "" : nullToEmpty(existing.getRoleName()));
        TextArea description = new TextArea(isNew ? "" : nullToEmpty(existing.getDescription()));
        description.setPrefRowCount(3);

        VBox body = buildFormBody();
        body.getChildren().addAll(
                fieldBlock("角色编码", roleCode),
                fieldBlock("角色名称", roleName),
                fieldBlock("描述", description)
        );

        String title = isNew ? "新增角色" : "编辑角色";
        String subtitle = isNew ? "创建一个新的系统角色"
                : "修改角色 " + existing.getRoleCode() + " 的基本信息";

        Optional<Boolean> saved = showCustomForm(owner, title, subtitle, body, () -> {
            if (roleCode.getText().trim().isEmpty()) {
                showWarning(owner, "提示", "角色编码不能为空");
                return false;
            }
            if (roleName.getText().trim().isEmpty()) {
                showWarning(owner, "提示", "角色名称不能为空");
                return false;
            }
            return true;
        });

        if (saved.isPresent() && saved.get()) {
            RoleFormData data = new RoleFormData();
            data.roleCode = roleCode.getText().trim();
            data.roleName = roleName.getText().trim();
            data.description = description.getText().trim();
            onSave.accept(data);
        }
    }

    public static void showPermissionForm(Window owner, boolean isNew, io.javafxboot.entity.Permission existing,
                                          java.util.List<io.javafxboot.entity.Permission> allPermissions,
                                          Long defaultParentId,
                                          Consumer<PermissionFormData> onSave) {
        TextField permissionCode = new TextField(isNew ? "" : existing.getPermissionCode());
        permissionCode.setDisable(!isNew);
        TextField permissionName = new TextField(isNew ? "" : nullToEmpty(existing.getPermissionName()));
        ComboBox<String> permissionType = new ComboBox<>();
        permissionType.getItems().addAll("MENU", "BUTTON", "API");
        if (isNew) {
            permissionType.getSelectionModel().selectFirst();
        } else {
            permissionType.getSelectionModel().select(existing.getPermissionType() == null ? "MENU" : existing.getPermissionType());
        }

        ComboBox<SelectItem> parentBox = new ComboBox<>();
        parentBox.getItems().add(new SelectItem(0L, "无（顶级权限）"));
        if (allPermissions != null) {
            for (io.javafxboot.entity.Permission p : allPermissions) {
                if (!isNew && existing.getId().equals(p.getId())) {
                    continue;
                }
                parentBox.getItems().add(new SelectItem(p.getId(), p.getPermissionName() + " (" + p.getPermissionCode() + ")"));
            }
        }
        Long initialParentId = isNew ? defaultParentId : existing.getParentId();
        if (initialParentId == null) {
            initialParentId = 0L;
        }
        final Long selectedParentId = initialParentId;
        parentBox.getItems().stream()
                .filter(item -> item.id.equals(selectedParentId))
                .findFirst()
                .ifPresent(item -> parentBox.getSelectionModel().select(item));

        TextField path = new TextField(isNew ? "" : nullToEmpty(existing.getPath()));
        TextField sortOrder = new TextField(isNew ? "0" : String.valueOf(existing.getSortOrder() == null ? 0 : existing.getSortOrder()));
        TextArea description = new TextArea(isNew ? "" : nullToEmpty(existing.getDescription()));
        description.setPrefRowCount(2);

        VBox body = buildFormBody();
        body.getChildren().addAll(
                fieldBlock("权限编码", permissionCode),
                fieldBlock("权限名称", permissionName),
                fieldBlock("权限类型", permissionType),
                fieldBlock("父级权限", parentBox),
                fieldBlock("路径", path),
                fieldBlock("排序", sortOrder),
                fieldBlock("描述", description)
        );

        String title = isNew ? "新增权限" : "编辑权限";
        String subtitle = isNew ? "创建一个新的系统权限"
                : "修改权限 " + existing.getPermissionCode() + " 的基本信息";

        Optional<Boolean> saved = showCustomForm(owner, title, subtitle, body, () -> {
            if (permissionCode.getText().trim().isEmpty()) {
                showWarning(owner, "提示", "权限编码不能为空");
                return false;
            }
            if (permissionName.getText().trim().isEmpty()) {
                showWarning(owner, "提示", "权限名称不能为空");
                return false;
            }
            return true;
        });

        if (saved.isPresent() && saved.get()) {
            PermissionFormData data = new PermissionFormData();
            data.permissionCode = permissionCode.getText().trim();
            data.permissionName = permissionName.getText().trim();
            data.permissionType = permissionType.getSelectionModel().getSelectedItem();
            data.path = path.getText().trim();
            data.description = description.getText().trim();
            try {
                data.sortOrder = Integer.parseInt(sortOrder.getText().trim());
            } catch (NumberFormatException e) {
                data.sortOrder = 0;
            }
            SelectItem parent = parentBox.getSelectionModel().getSelectedItem();
            data.parentId = parent == null ? 0L : parent.id;
            onSave.accept(data);
        }
    }

    public static Optional<List<Long>> showMultiSelect(Window owner, String title, String subtitle,
                                                       List<SelectItem> items, List<Long> selectedIds) {
        VBox checkBoxContainer = new VBox();
        checkBoxContainer.setSpacing(8);
        checkBoxContainer.getStyleClass().add("dialog-checkbox-list");

        List<CheckBox> checkBoxes = new ArrayList<>();
        for (SelectItem item : items) {
            CheckBox checkBox = new CheckBox(item.label);
            checkBox.setUserData(item.id);
            if (selectedIds != null && selectedIds.contains(item.id)) {
                checkBox.setSelected(true);
            }
            checkBoxes.add(checkBox);
            checkBoxContainer.getChildren().add(checkBox);
        }

        ScrollPane scrollPane = new ScrollPane(checkBoxContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(260);
        scrollPane.getStyleClass().add("dialog-scroll-pane");

        VBox body = buildFormBody();
        body.getChildren().add(scrollPane);

        Optional<Boolean> saved = showCustomForm(owner, title, subtitle, body, () -> true);
        if (saved.isPresent() && saved.get()) {
            List<Long> result = new ArrayList<>();
            for (CheckBox checkBox : checkBoxes) {
                if (checkBox.isSelected()) {
                    result.add((Long) checkBox.getUserData());
                }
            }
            return Optional.of(result);
        }
        return Optional.empty();
    }

    public static Optional<String> showSeleniumUrlInput(Window owner, String defaultUrl) {
        TextField urlField = new TextField(defaultUrl == null ? "https://www.baidu.com" : defaultUrl);
        ComboBox<String> preset = new ComboBox<>();
        preset.getItems().addAll(
                "https://www.baidu.com",
                "https://www.bing.com",
                "https://example.com"
        );
        preset.setPromptText("快速选择预设 URL");
        preset.setOnAction(e -> {
            if (preset.getValue() != null) {
                urlField.setText(preset.getValue());
            }
        });

        VBox body = buildFormBody();
        body.getChildren().addAll(
                fieldBlock("预设", preset),
                fieldBlock("目标 URL", urlField)
        );

        Optional<Boolean> saved = showCustomForm(owner, "运行 Selenium 脚本",
                "输入要打开的网页地址，将在后台启动浏览器", body, () -> {
                    if (urlField.getText() == null || urlField.getText().trim().isEmpty()) {
                        showWarning(owner, "提示", "URL 不能为空");
                        return false;
                    }
                    return true;
                });

        if (saved.isPresent() && saved.get()) {
            return Optional.of(urlField.getText().trim());
        }
        return Optional.empty();
    }

    public static Optional<Boolean> showForm(Window owner, String title, String subtitle,
                                             VBox body, java.util.function.Supplier<Boolean> validator) {
        return showCustomForm(owner, title, subtitle, body, validator::get);
    }

    private static Optional<Boolean> showCustomForm(Window owner, String title, String subtitle,
                                                    VBox body, Validator validator) {
        Stage stage = new Stage(StageStyle.UNDECORATED);
        stage.initModality(Modality.APPLICATION_MODAL);
        if (owner != null) {
            stage.initOwner(owner);
        }

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("dialog-form-title");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("dialog-form-subtitle");
        VBox header = new VBox(titleLabel, subtitleLabel);
        header.getStyleClass().add("dialog-form-header");

        Button btnCancel = new Button("取消");
        btnCancel.getStyleClass().addAll("btn", "btn-default");
        btnCancel.setOnAction(e -> {
            stage.setUserData(false);
            stage.close();
        });

        Button btnSave = new Button("保存");
        btnSave.getStyleClass().addAll("btn", "btn-primary");
        btnSave.setDefaultButton(true);
        btnSave.setOnAction(e -> {
            if (validator.validate()) {
                stage.setUserData(true);
                stage.close();
            }
        });

        HBox footer = new HBox(btnCancel, btnSave);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setSpacing(12);
        footer.getStyleClass().add("dialog-form-footer");

        VBox root = new VBox(header, body, footer);
        root.getStyleClass().add("dialog-form-root");

        javafx.scene.Scene scene = new javafx.scene.Scene(root);
        applyThemeToScene(scene);
        stage.setScene(scene);
        stage.setUserData(false);

        stage.showAndWait();
        return Optional.of(Boolean.TRUE.equals(stage.getUserData()));
    }

    private static void applyThemeToScene(javafx.scene.Scene scene) {
        ThemeManager themeManager = ThemeManager.getInstance();
        if (themeManager != null) {
            themeManager.applyDialogScene(scene);
        } else {
            scene.getStylesheets().add(DialogHelper.class.getResource(DIALOG_CSS).toExternalForm());
        }
    }

    private static VBox buildFormBody() {
        VBox body = new VBox();
        body.setSpacing(14);
        body.getStyleClass().add("dialog-form-body");
        return body;
    }

    private static VBox fieldBlock(String labelText, Control input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("dialog-field-label");
        return new VBox(6, label, input);
    }

    private static void showAlert(Window owner, String title, String message, Alert.AlertType type) {
        createAlert(owner, title, message, type).showAndWait();
    }

    private static Alert createAlert(Window owner, String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        if (owner != null) {
            alert.initOwner(owner);
        }

        DialogPane pane = alert.getDialogPane();
        pane.getStyleClass().add("app-dialog");
        alert.setOnShown(e -> {
            if (pane.getScene() != null) {
                applyThemeToScene(pane.getScene());
            }
            applyDialogButtonStyle(pane);
        });
        return alert;
    }

    private static void applyDialogButtonStyle(DialogPane pane) {
        Button ok = (Button) pane.lookupButton(ButtonType.OK);
        if (ok != null) {
            ok.setText("确定");
            ok.getStyleClass().addAll("btn", "btn-primary");
        }
        Button cancel = (Button) pane.lookupButton(ButtonType.CANCEL);
        if (cancel != null) {
            cancel.setText("取消");
            cancel.getStyleClass().addAll("btn", "btn-default");
        }
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    public static void showDetail(Window owner, String title, String subtitle, javafx.scene.Node content) {
        Stage stage = new Stage(StageStyle.UNDECORATED);
        stage.initModality(Modality.APPLICATION_MODAL);
        if (owner != null) {
            stage.initOwner(owner);
        }

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("dialog-form-title");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("dialog-form-subtitle");
        VBox header = new VBox(titleLabel, subtitleLabel);
        header.getStyleClass().add("dialog-form-header");

        Button btnOk = new Button("确定");
        btnOk.getStyleClass().addAll("btn", "btn-primary");
        btnOk.setDefaultButton(true);
        btnOk.setOnAction(e -> stage.close());
        HBox footer = new HBox(btnOk);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setSpacing(12);
        footer.getStyleClass().add("dialog-form-footer");

        VBox root = new VBox(header, content, footer);
        root.getStyleClass().add("dialog-form-root");
        javafx.scene.Scene scene = new javafx.scene.Scene(root);
        applyThemeToScene(scene);
        stage.setScene(scene);
        stage.showAndWait();
    }

    @FunctionalInterface
    private interface Validator {
        boolean validate();
    }
}
