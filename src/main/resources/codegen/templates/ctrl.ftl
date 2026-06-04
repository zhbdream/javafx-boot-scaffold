package ${basePackage}.ctrl;

import ${basePackage}.entity.${className};
import ${basePackage}.exception.BusinessException;
import ${basePackage}.exception.GlobalExceptionHandler;
import ${basePackage}.service.${className}Service;
import ${basePackage}.util.DialogHelper;
import ${basePackage}.util.ViewNavigator;
<#if hasLocalDate || hasLocalDateTime>
import ${basePackage}.util.DateUtil;
</#if>
<#if hasBigDecimal>
import java.math.BigDecimal;
</#if>
<#if hasLocalDate>
import java.time.LocalDate;
</#if>
<#if hasLocalDateTime>
import java.time.LocalDateTime;
</#if>
import ${basePackage}.view.MainView;
import java.time.LocalDate;
import de.felixroske.jfxsupport.FXMLController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.URL;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
<#assign hasBigDecimal = false>
<#assign hasLocalDate = false>
<#assign hasLocalDateTime = false>
<#list table.formColumns as col>
<#if col.javaTypeSimple == "BigDecimal"><#assign hasBigDecimal = true></#if>
<#if col.javaTypeSimple == "LocalDate"><#assign hasLocalDate = true></#if>
<#if col.javaTypeSimple == "LocalDateTime"><#assign hasLocalDateTime = true></#if>
</#list>

@Slf4j
@FXMLController
public class ${className}ManageCtrl implements Initializable {

    @Autowired
    private ${className}Service ${classNameLower}Service;

    @Autowired
    private GlobalExceptionHandler exceptionHandler;

    @FXML
    private TextField txtKeyword;
    @FXML
    private TableView<${className}> tblData;
<#list table.listColumns as col>
    @FXML
    private TableColumn<${className}, String> ${col.columnVarName};
</#list>

    @Override
    public void initialize(URL location, ResourceBundle resources) {
<#list table.listColumns as col>
        ${col.columnVarName}.setCellValueFactory(data -> new SimpleStringProperty(toStr(data.getValue().get${col.fieldName?cap_first}())));
</#list>
        loadData();
    }

    public void onSearch() { loadData(); }

    public void onRefresh() {
        txtKeyword.clear();
        loadData();
    }

    public void onBack() { ViewNavigator.show(MainView.class); }

    public void onAdd() { showForm(null); }

    public void onEdit() {
        ${className} selected = tblData.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择记录");
            return;
        }
        showForm(selected);
    }

    public void onDelete() {
        ${className} selected = tblData.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择记录");
            return;
        }
        if (!DialogHelper.showConfirm(getWindow(), "确认删除", "确认删除该记录吗？")) {
            return;
        }
        try {
            ${classNameLower}Service.deleteRecord(selected.getId());
            loadData();
            DialogHelper.showInfo(getWindow(), "成功", "删除成功");
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
        }
    }

    private void loadData() {
        try {
            String keyword = txtKeyword.getText() == null ? "" : txtKeyword.getText().trim();
            tblData.setItems(FXCollections.observableArrayList(${classNameLower}Service.listAll(keyword)));
        } catch (Exception e) {
            log.error("加载数据失败", e);
            DialogHelper.showWarning(getWindow(), "错误", "加载数据失败");
        }
    }

    private void showForm(${className} existing) {
        boolean isNew = existing == null;
        Map<String, Control> inputs = new java.util.LinkedHashMap<String, Control>();
<#list table.formColumns as col>
        Control ${col.fieldName}Field = createInput("${col.javaTypeSimple}", isNew ? "" : toStr(existing.get${col.fieldName?cap_first}()));
        inputs.put("${col.fieldName}", ${col.fieldName}Field);
</#list>

        VBox body = new VBox(14);
        body.getStyleClass().add("dialog-form-body");
<#list table.formColumns as col>
        body.getChildren().add(fieldBlock("${col.label}", inputs.get("${col.fieldName}")));
</#list>

        Optional<Boolean> saved = showCustomForm(getWindow(),
                isNew ? "新增${moduleName}" : "编辑${moduleName}",
                isNew ? "创建一条新记录" : "修改记录信息",
                body);

        if (saved.isPresent() && saved.get()) {
            try {
                ${className} record = isNew ? new ${className}() : new ${className}();
                if (!isNew) {
                    record.setId(existing.getId());
                }
<#list table.formColumns as col>
                record.set${col.fieldName?cap_first}(parse${col.javaTypeSimple}(readInput(inputs.get("${col.fieldName}"))));
</#list>
                if (isNew) {
                    ${classNameLower}Service.createRecord(record);
                } else {
                    ${classNameLower}Service.updateRecord(record);
                }
                loadData();
                DialogHelper.showInfo(getWindow(), "成功", isNew ? "创建成功" : "更新成功");
            } catch (BusinessException e) {
                DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
            } catch (Exception e) {
                DialogHelper.showWarning(getWindow(), "操作失败", "字段格式不正确");
            }
        }
    }

    private VBox fieldBlock(String labelText, Control input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("dialog-field-label");
        return new VBox(6, label, input);
    }

    private Optional<Boolean> showCustomForm(Window owner, String title, String subtitle, VBox body) {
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
        btnCancel.setOnAction(e -> { stage.setUserData(false); stage.close(); });
        Button btnSave = new Button("保存");
        btnSave.getStyleClass().addAll("btn", "btn-primary");
        btnSave.setDefaultButton(true);
        btnSave.setOnAction(e -> { stage.setUserData(true); stage.close(); });
        HBox footer = new HBox(btnCancel, btnSave);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setSpacing(12);
        footer.getStyleClass().add("dialog-form-footer");

        VBox root = new VBox(header, body, footer);
        root.getStyleClass().add("dialog-form-root");
        javafx.scene.Scene scene = new javafx.scene.Scene(root);
        scene.getStylesheets().add(getClass().getResource("/css/dialog.css").toExternalForm());
        stage.setScene(scene);
        stage.setUserData(false);
        stage.showAndWait();
        return Optional.of(Boolean.TRUE.equals(stage.getUserData()));
    }

    private String toStr(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private Control createInput(String javaType, String initial) {
        if ("LocalDate".equals(javaType)) {
            DatePicker picker = new DatePicker();
            if (initial != null && !initial.isEmpty()) {
                try {
                    picker.setValue(LocalDate.parse(initial));
                } catch (Exception ignored) {
                }
            }
            return picker;
        }
        TextField field = new TextField(initial == null ? "" : initial);
        if ("LocalDateTime".equals(javaType)) {
            field.setPromptText("yyyy-MM-dd HH:mm:ss");
        } else if ("BigDecimal".equals(javaType)) {
            field.setPromptText("数值");
        }
        return field;
    }

    private String readInput(Control control) {
        if (control instanceof TextField) {
            return ((TextField) control).getText();
        }
        if (control instanceof DatePicker) {
            LocalDate value = ((DatePicker) control).getValue();
            return value == null ? "" : value.toString();
        }
        return "";
    }

<#list table.formColumns as col>
    private ${col.javaTypeSimple} parse${col.javaTypeSimple}(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
<#if col.javaTypeSimple == "String">
        return text.trim();
<#elseif col.javaTypeSimple == "Long">
        return Long.valueOf(text.trim());
<#elseif col.javaTypeSimple == "Integer">
        return Integer.valueOf(text.trim());
<#elseif col.javaTypeSimple == "Boolean">
        return Boolean.valueOf(text.trim());
<#elseif col.javaTypeSimple == "BigDecimal">
        return new BigDecimal(text.trim());
<#elseif col.javaTypeSimple == "LocalDate">
        return DateUtil.parseDate(text.trim());
<#elseif col.javaTypeSimple == "LocalDateTime">
        return DateUtil.parseDateTime(text.trim());
<#else>
        return null;
</#if>
    }

</#list>
    private Window getWindow() {
        return tblData.getScene() != null ? tblData.getScene().getWindow() : null;
    }
}
