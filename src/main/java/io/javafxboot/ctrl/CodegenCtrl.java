package io.javafxboot.ctrl;

import io.javafxboot.codegen.model.CodegenConfig;
import io.javafxboot.codegen.model.ColumnMeta;
import io.javafxboot.codegen.model.TableMeta;
import io.javafxboot.codegen.service.CodegenIntegrationService;
import io.javafxboot.codegen.service.CodegenService;
import io.javafxboot.codegen.service.DatabaseMetaService;
import io.javafxboot.codegen.util.CodegenIntegrationHelper;
import io.javafxboot.config.PermissionInterceptor;
import io.javafxboot.util.DialogHelper;
import io.javafxboot.util.ViewNavigator;
import io.javafxboot.view.MainView;
import de.felixroske.jfxsupport.FXMLController;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Window;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;

@Slf4j
@FXMLController
public class CodegenCtrl implements Initializable {

    @Autowired
    private DatabaseMetaService databaseMetaService;

    @Autowired
    private CodegenService codegenService;

    @Autowired
    private CodegenIntegrationService codegenIntegrationService;

    @Autowired
    private PermissionInterceptor permissionInterceptor;

    @FXML
    private ListView<String> lstTables;
    @FXML
    private TableView<ColumnMeta> tblColumns;
    @FXML
    private TableColumn<ColumnMeta, String> colName;
    @FXML
    private TableColumn<ColumnMeta, String> colType;
    @FXML
    private TableColumn<ColumnMeta, String> colJavaType;
    @FXML
    private TableColumn<ColumnMeta, String> colComment;
    @FXML
    private TextField txtAuthor;
    @FXML
    private TextField txtModuleName;
    @FXML
    private TextField txtOutputPath;
    @FXML
    private CheckBox chkWriteToSrc;
    @FXML
    private CheckBox chkAutoRegister;
    @FXML
    private Label lblPreview;
    @FXML
    private TextArea txtLog;

    private TableMeta currentTable;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getColumnName()));
        colType.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDbType()));
        colJavaType.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJavaTypeSimple()));
        colComment.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getColumnComment() == null ? "" : d.getValue().getColumnComment()));

        txtAuthor.setText("codegen");
        txtOutputPath.setText(System.getProperty("user.dir"));
        chkWriteToSrc.setSelected(false);
        chkAutoRegister.setSelected(true);
        lstTables.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        lstTables.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadTableMeta(newVal);
            }
        });

        loadTables();
    }

    public void onRefreshTables() {
        loadTables();
    }

    public void onBrowseOutput() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("选择输出根目录");
        File dir = chooser.showDialog(getWindow());
        if (dir != null) {
            txtOutputPath.setText(dir.getAbsolutePath());
        }
    }

    public void onPreview() {
        if (!validateSelection()) {
            return;
        }
        try {
            CodegenConfig config = buildConfig();
            int fileCount = codegenService.preview(currentTable, config).size();
            lblPreview.setText("预览：" + currentTable.getClassName() + " · " + fileCount + " 个文件");
            appendLog("预览完成：" + currentTable.getTableName() + " -> " + currentTable.getClassName());
        } catch (Exception e) {
            log.error("预览失败", e);
            DialogHelper.showWarning(getWindow(), "预览失败", e.getMessage());
        }
    }

    public void onGenerate() {
        if (!permissionInterceptor.checkPermission("CODE_GEN")) {
            return;
        }
        List<TableMeta> targets = resolveTargetTables();
        if (targets.isEmpty()) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择一张或多张数据表");
            return;
        }
        if (chkWriteToSrc.isSelected()) {
            if (!DialogHelper.showConfirm(getWindow(), "确认写入",
                    "将直接写入 src/main 目录，可能覆盖已有文件。\n确认继续？")) {
                return;
            }
        }

        CodegenConfig config = buildConfig();
        Task<List<String>> task = new Task<List<String>>() {
            @Override
            protected List<String> call() {
                if (targets.size() == 1) {
                    applyModuleName(targets.get(0));
                    return codegenService.generate(targets.get(0), config);
                }
                for (TableMeta table : targets) {
                    applyModuleName(table);
                }
                return codegenService.generateBatch(targets, config);
            }
        };
        task.setOnSucceeded(e -> {
            List<String> paths = task.getValue();
            appendLog("生成成功，共 " + paths.size() + " 个文件");
            for (String path : paths) {
                appendLog("  · " + path);
            }
            if (targets.size() == 1) {
                TableMeta table = targets.get(0);
                appendLog(config.isAutoRegisterPermission()
                        ? "权限已自动注册：" + table.getPermissionCode()
                        : "未自动注册权限，请按集成向导操作");
                CodegenIntegrationHelper.showWizard(getWindow(), table, config.isAutoRegisterPermission(),
                        codegenIntegrationService.buildIntegrationGuide(table));
            } else {
                List<String> codes = new ArrayList<>();
                if (config.isAutoRegisterPermission()) {
                    for (TableMeta table : targets) {
                        codes.add(table.getPermissionCode());
                    }
                }
                CodegenIntegrationHelper.showBatchSummary(getWindow(), codes, paths.size());
                appendLog("批量生成完成，共 " + targets.size() + " 张表");
            }
        });
        task.setOnFailed(e -> {
            log.error("生成失败", task.getException());
            DialogHelper.showWarning(getWindow(), "生成失败", task.getException().getMessage());
        });
        new Thread(task).start();
    }

    public void onIntegrationWizard() {
        if (!validateSelection()) {
            return;
        }
        CodegenIntegrationHelper.showWizard(getWindow(), currentTable, false,
                codegenIntegrationService.buildIntegrationGuide(currentTable));
    }

    public void onBack() {
        ViewNavigator.show(MainView.class);
    }

    private List<TableMeta> resolveTargetTables() {
        List<String> selected = new ArrayList<>(lstTables.getSelectionModel().getSelectedItems());
        if (selected.isEmpty() && currentTable != null) {
            selected.add(currentTable.getTableName());
        }
        List<TableMeta> tables = new ArrayList<>();
        for (String tableName : selected) {
            try {
                tables.add(databaseMetaService.loadTableMeta(tableName));
            } catch (Exception e) {
                appendLog("跳过表 " + tableName + "：" + e.getMessage());
            }
        }
        return tables;
    }

    private void applyModuleName(TableMeta table) {
        if (txtModuleName.getText() != null && !txtModuleName.getText().trim().isEmpty()
                && table == currentTable) {
            table.setModuleName(txtModuleName.getText().trim());
        }
    }

    private void loadTables() {
        try {
            lstTables.setItems(FXCollections.observableArrayList(databaseMetaService.listTables()));
            appendLog("已加载 " + lstTables.getItems().size() + " 张表（支持 Ctrl/Shift 多选批量生成）");
        } catch (Exception e) {
            log.error("加载表失败", e);
            DialogHelper.showWarning(getWindow(), "错误", "加载数据表失败：" + e.getMessage());
        }
    }

    private void loadTableMeta(String tableName) {
        try {
            currentTable = databaseMetaService.loadTableMeta(tableName);
            tblColumns.setItems(FXCollections.observableArrayList(currentTable.getColumns()));
            txtModuleName.setText(currentTable.getModuleName());
            lblPreview.setText("已选表：" + tableName + " → " + currentTable.getClassName()
                    + " · 权限码 " + currentTable.getPermissionCode());
        } catch (Exception e) {
            log.error("加载表结构失败", e);
            DialogHelper.showWarning(getWindow(), "错误", e.getMessage());
        }
    }

    private CodegenConfig buildConfig() {
        CodegenConfig config = new CodegenConfig();
        config.setAuthor(txtAuthor.getText() == null ? "codegen" : txtAuthor.getText().trim());
        config.setBasePackage("io.javafxboot");
        config.setProjectRoot(txtOutputPath.getText().trim());
        config.setWriteToSrc(chkWriteToSrc.isSelected());
        config.setAutoRegisterPermission(chkAutoRegister.isSelected());
        return config;
    }

    private boolean validateSelection() {
        if (currentTable == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择一张数据表");
            return false;
        }
        if (txtOutputPath.getText() == null || txtOutputPath.getText().trim().isEmpty()) {
            DialogHelper.showWarning(getWindow(), "提示", "请指定输出目录");
            return false;
        }
        return true;
    }

    private void appendLog(String message) {
        txtLog.appendText(message + "\n");
    }

    private Window getWindow() {
        return lstTables.getScene() != null ? lstTables.getScene().getWindow() : null;
    }
}
