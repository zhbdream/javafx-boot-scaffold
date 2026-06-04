package io.javafxboot.ctrl;

import io.javafxboot.codegen.model.ColumnMeta;
import io.javafxboot.codegen.model.TableMeta;
import io.javafxboot.config.PermissionInterceptor;
import io.javafxboot.dbbrowser.model.ColumnStat;
import io.javafxboot.dbbrowser.model.DbPageResult;
import io.javafxboot.dbbrowser.service.DbBrowserService;
import io.javafxboot.dbbrowser.util.DbValueConverter;
import io.javafxboot.util.DialogHelper;
import io.javafxboot.util.ViewNavigator;
import io.javafxboot.view.MainView;
import de.felixroske.jfxsupport.FXMLController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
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
import java.util.*;

@Slf4j
@FXMLController
public class DbBrowserCtrl implements Initializable {

    private static final int PAGE_SIZE = 20;

    @Autowired
    private DbBrowserService dbBrowserService;

    @Autowired
    private io.javafxboot.codegen.service.DatabaseMetaService databaseMetaService;

    @Autowired
    private PermissionInterceptor permissionInterceptor;

    @FXML
    private ListView<String> lstTables;
    @FXML
    private TableView<Map<String, Object>> tblData;
    @FXML
    private TableView<ColumnStat> tblStats;
    @FXML
    private TableColumn<ColumnStat, String> statColumn;
    @FXML
    private TableColumn<ColumnStat, String> statLabel;
    @FXML
    private TableColumn<ColumnStat, String> statType;
    @FXML
    private TableColumn<ColumnStat, String> statValue;
    @FXML
    private Label lblTableInfo;
    @FXML
    private Label lblPageInfo;
    @FXML
    private TabPane tabPane;

    private TableMeta currentMeta;
    private int currentPage = 1;
    private long totalPages = 1;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        statColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getColumnName()));
        statLabel.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLabel()));
        statType.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatType()));
        statValue.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getValue()));

        lstTables.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectTable(newVal);
            }
        });
        loadTables();
    }

    public void onRefreshTables() {
        loadTables();
    }

    public void onRefreshData() {
        if (currentMeta != null) {
            loadPage(currentPage);
        }
    }

    public void onPrevPage() {
        if (currentPage > 1) {
            loadPage(currentPage - 1);
        }
    }

    public void onNextPage() {
        if (currentPage < totalPages) {
            loadPage(currentPage + 1);
        }
    }

    public void onAdd() {
        if (!checkTableSelected()) {
            return;
        }
        showRowForm(null);
    }

    public void onEdit() {
        if (!checkTableSelected()) {
            return;
        }
        Map<String, Object> selected = tblData.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择一行数据");
            return;
        }
        showRowForm(selected);
    }

    public void onDelete() {
        if (!permissionInterceptor.checkPermission("DB_BROWSER")) {
            return;
        }
        if (!checkTableSelected() || currentMeta.getPrimaryKeyColumn() == null) {
            DialogHelper.showWarning(getWindow(), "提示", "该表无主键，无法删除");
            return;
        }
        Map<String, Object> selected = tblData.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择一行数据");
            return;
        }
        if (!DialogHelper.showConfirm(getWindow(), "确认删除", "确认删除选中记录吗？")) {
            return;
        }
        try {
            String pkName = currentMeta.getPrimaryKeyColumn().getColumnName();
            dbBrowserService.deleteRow(currentMeta.getTableName(), selected.get(pkName));
            loadPage(currentPage);
            DialogHelper.showInfo(getWindow(), "成功", "删除成功");
        } catch (Exception e) {
            log.error("删除失败", e);
            DialogHelper.showWarning(getWindow(), "删除失败", e.getMessage());
        }
    }

    public void onComputeStats() {
        if (!checkTableSelected()) {
            return;
        }
        Task<List<ColumnStat>> task = new Task<List<ColumnStat>>() {
            @Override
            protected List<ColumnStat> call() {
                return dbBrowserService.computeStats(currentMeta.getTableName());
            }
        };
        task.setOnSucceeded(e -> {
            tblStats.setItems(FXCollections.observableArrayList(task.getValue()));
            tabPane.getSelectionModel().select(1);
        });
        task.setOnFailed(e -> DialogHelper.showWarning(getWindow(), "统计失败", task.getException().getMessage()));
        new Thread(task).start();
    }

    public void onBack() {
        ViewNavigator.show(MainView.class);
    }

    private void loadTables() {
        try {
            lstTables.setItems(FXCollections.observableArrayList(databaseMetaService.listTables()));
        } catch (Exception e) {
            log.error("加载表失败", e);
            DialogHelper.showWarning(getWindow(), "错误", e.getMessage());
        }
    }

    private void selectTable(String tableName) {
        try {
            currentMeta = dbBrowserService.loadTable(tableName);
            lblTableInfo.setText(tableName + " · " + currentMeta.getColumns().size() + " 列");
            rebuildColumns();
            loadPage(1);
            tblStats.getItems().clear();
        } catch (Exception e) {
            log.error("加载表失败", e);
            DialogHelper.showWarning(getWindow(), "错误", e.getMessage());
        }
    }

    private void rebuildColumns() {
        tblData.getColumns().clear();
        for (ColumnMeta column : currentMeta.getColumns()) {
            if ("password".equals(column.getFieldName())) {
                continue;
            }
            TableColumn<Map<String, Object>, String> col = new TableColumn<>(column.getLabel());
            String columnName = column.getColumnName();
            col.setCellValueFactory(data -> new SimpleStringProperty(
                    DbValueConverter.format(data.getValue().get(columnName))));
            col.setPrefWidth(120);
            tblData.getColumns().add(col);
        }
    }

    private void loadPage(int page) {
        Task<DbPageResult> task = new Task<DbPageResult>() {
            @Override
            protected DbPageResult call() {
                return dbBrowserService.queryPage(currentMeta.getTableName(), page, PAGE_SIZE);
            }
        };
        task.setOnSucceeded(e -> {
            DbPageResult result = task.getValue();
            currentPage = result.getPage();
            totalPages = result.getTotal() == 0 ? 1 : (result.getTotal() + PAGE_SIZE - 1) / PAGE_SIZE;
            tblData.setItems(FXCollections.observableArrayList(result.getRows()));
            lblPageInfo.setText("第 " + currentPage + " / " + totalPages + " 页，共 " + result.getTotal() + " 条");
        });
        task.setOnFailed(e -> DialogHelper.showWarning(getWindow(), "查询失败", task.getException().getMessage()));
        new Thread(task).start();
    }

    private void showRowForm(Map<String, Object> existing) {
        boolean isNew = existing == null;
        Map<String, Control> inputs = new LinkedHashMap<>();
        VBox body = new VBox(14);
        body.getStyleClass().add("dialog-form-body");

        for (ColumnMeta column : currentMeta.getFormColumns()) {
            Control input = createInput(column, existing);
            inputs.put(column.getColumnName(), input);
            body.getChildren().add(fieldBlock(column.getLabel(), input));
        }
        if (isNew && currentMeta.getPrimaryKeyColumn() != null) {
            ColumnMeta pk = currentMeta.getPrimaryKeyColumn();
            if (!inputs.containsKey(pk.getColumnName())) {
                Control input = createInput(pk, null);
                inputs.put(pk.getColumnName(), input);
                body.getChildren().add(fieldBlock(pk.getLabel() + "（主键，可留空自增）", input));
            }
        }

        Optional<Boolean> saved = showCustomForm(getWindow(),
                isNew ? "新增记录" : "编辑记录",
                currentMeta.getTableName(),
                body);

        if (saved.isPresent() && saved.get()) {
            try {
                Map<String, Object> values = new LinkedHashMap<>();
                for (ColumnMeta column : currentMeta.getColumns()) {
                    Control control = inputs.get(column.getColumnName());
                    if (control == null) {
                        continue;
                    }
                    String text = readControlText(control);
                    if (text.isEmpty() && !column.isPrimaryKey()) {
                        values.put(column.getColumnName(), null);
                    } else if (!text.isEmpty()) {
                        values.put(column.getColumnName(), DbValueConverter.parse(column, text));
                    }
                }
                if (isNew) {
                    dbBrowserService.insertRow(currentMeta.getTableName(), values);
                } else {
                    String pkName = currentMeta.getPrimaryKeyColumn().getColumnName();
                    values.put(pkName, existing.get(pkName));
                    dbBrowserService.updateRow(currentMeta.getTableName(), values);
                }
                loadPage(currentPage);
                DialogHelper.showInfo(getWindow(), "成功", isNew ? "新增成功" : "更新成功");
            } catch (Exception e) {
                log.error("保存失败", e);
                DialogHelper.showWarning(getWindow(), "保存失败", e.getMessage());
            }
        }
    }

    private Control createInput(ColumnMeta column, Map<String, Object> existing) {
        String initial = existing == null ? "" : DbValueConverter.format(existing.get(column.getColumnName()));
        if ("LocalDate".equals(column.getJavaTypeSimple())) {
            DatePicker picker = new DatePicker();
            if (!initial.isEmpty()) {
                try {
                    picker.setValue(java.time.LocalDate.parse(initial));
                } catch (Exception ignored) {
                }
            }
            return picker;
        }
        TextField field = new TextField(initial);
        if ("LocalDateTime".equals(column.getJavaTypeSimple())) {
            field.setPromptText("yyyy-MM-dd HH:mm:ss");
        } else if ("BigDecimal".equals(column.getJavaTypeSimple())) {
            field.setPromptText("数值");
        }
        return field;
    }

    private String readControlText(Control control) {
        if (control instanceof TextField) {
            return ((TextField) control).getText();
        }
        if (control instanceof DatePicker) {
            java.time.LocalDate date = ((DatePicker) control).getValue();
            return date == null ? "" : date.toString();
        }
        return "";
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
        btnCancel.setOnAction(e -> {
            stage.setUserData(false);
            stage.close();
        });
        Button btnSave = new Button("保存");
        btnSave.getStyleClass().addAll("btn", "btn-primary");
        btnSave.setDefaultButton(true);
        btnSave.setOnAction(e -> {
            stage.setUserData(true);
            stage.close();
        });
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

    private boolean checkTableSelected() {
        if (currentMeta == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择数据表");
            return false;
        }
        return true;
    }

    private Window getWindow() {
        return lstTables.getScene() != null ? lstTables.getScene().getWindow() : null;
    }
}
