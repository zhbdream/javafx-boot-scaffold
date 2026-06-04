package io.javafxboot.ctrl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.javafxboot.config.PermissionInterceptor;
import io.javafxboot.entity.OperateLog;
import io.javafxboot.service.OperateLogService;
import io.javafxboot.util.DateUtil;
import io.javafxboot.util.DialogHelper;
import io.javafxboot.util.ExcelUtil;
import io.javafxboot.util.ViewNavigator;
import io.javafxboot.view.MainView;
import de.felixroske.jfxsupport.FXMLController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;

@Slf4j
@FXMLController
public class OperateLogManageCtrl implements Initializable {

    private static final int PAGE_SIZE = 20;

    @Autowired
    private OperateLogService operateLogService;

    @Autowired
    private PermissionInterceptor permissionInterceptor;

    @FXML
    private TextField txtUsername;
    @FXML
    private TextField txtModule;
    @FXML
    private ComboBox<String> cmbStatus;
    @FXML
    private DatePicker dpStartDate;
    @FXML
    private DatePicker dpEndDate;
    @FXML
    private TableView<OperateLog> tblLogs;
    @FXML
    private TableColumn<OperateLog, String> colUsername;
    @FXML
    private TableColumn<OperateLog, String> colModule;
    @FXML
    private TableColumn<OperateLog, String> colOperateType;
    @FXML
    private TableColumn<OperateLog, String> colMethod;
    @FXML
    private TableColumn<OperateLog, String> colStatus;
    @FXML
    private TableColumn<OperateLog, String> colOperateTime;
    @FXML
    private TableColumn<OperateLog, String> colCostTime;
    @FXML
    private Label lblPageInfo;

    private int currentPage = 1;
    private long totalPages = 1;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cmbStatus.setItems(FXCollections.observableArrayList("全部", "成功", "失败"));
        cmbStatus.getSelectionModel().selectFirst();

        colUsername.setCellValueFactory(data -> new SimpleStringProperty(nullToEmpty(data.getValue().getUsername())));
        colModule.setCellValueFactory(data -> new SimpleStringProperty(nullToEmpty(data.getValue().getModule())));
        colOperateType.setCellValueFactory(data -> new SimpleStringProperty(nullToEmpty(data.getValue().getOperateType())));
        colMethod.setCellValueFactory(data -> new SimpleStringProperty(nullToEmpty(data.getValue().getMethod())));
        colStatus.setCellValueFactory(data -> {
            Integer status = data.getValue().getStatus();
            return new SimpleStringProperty(status != null && status == 1 ? "成功" : "失败");
        });
        colOperateTime.setCellValueFactory(data -> {
            if (data.getValue().getOperateTime() == null) {
                return new SimpleStringProperty("-");
            }
            return new SimpleStringProperty(DateUtil.format(data.getValue().getOperateTime()));
        });
        colCostTime.setCellValueFactory(data -> {
            Long cost = data.getValue().getCostTime();
            return new SimpleStringProperty(cost == null ? "-" : cost + " ms");
        });

        tblLogs.setRowFactory(tv -> {
            TableRow<OperateLog> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    showDetail(row.getItem());
                }
            });
            return row;
        });

        loadPage(1);
    }

    public void onSearch() {
        if (!validateDateRange()) {
            return;
        }
        loadPage(1);
    }

    public void onRefresh() {
        txtUsername.clear();
        txtModule.clear();
        cmbStatus.getSelectionModel().selectFirst();
        dpStartDate.setValue(null);
        dpEndDate.setValue(null);
        loadPage(1);
    }

    public void onExport() {
        if (!permissionInterceptor.hasPermission("OPERATE_LOG")) {
            DialogHelper.showWarning(getWindow(), "权限不足", "您没有导出操作日志的权限");
            return;
        }
        if (!validateDateRange()) {
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("导出操作日志");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel 文件", "*.xlsx"));
        chooser.setInitialFileName("operate_log_" + DateUtil.today() + ".xlsx");
        java.io.File file = chooser.showSaveDialog(getWindow());
        if (file == null) {
            return;
        }
        String path = file.getAbsolutePath();
        if (!path.toLowerCase().endsWith(".xlsx")) {
            path = path + ".xlsx";
        }
        try {
            List<OperateLog> logs = operateLogService.listForExport(
                    txtUsername.getText(),
                    txtModule.getText(),
                    parseStatus(),
                    resolveStartTime(),
                    resolveEndTime(),
                    5000
            );
            List<String> headers = Arrays.asList("用户", "模块", "类型", "方法", "状态", "操作时间", "耗时(ms)", "IP");
            List<List<String>> rows = new ArrayList<>();
            for (OperateLog item : logs) {
                rows.add(Arrays.asList(
                        nullToEmpty(item.getUsername()),
                        nullToEmpty(item.getModule()),
                        nullToEmpty(item.getOperateType()),
                        nullToEmpty(item.getMethod()),
                        item.getStatus() != null && item.getStatus() == 1 ? "成功" : "失败",
                        item.getOperateTime() == null ? "" : DateUtil.format(item.getOperateTime()),
                        item.getCostTime() == null ? "" : String.valueOf(item.getCostTime()),
                        nullToEmpty(item.getIp())
                ));
            }
            boolean ok = ExcelUtil.writeExcelWithHeaders(path, headers, rows, "操作日志");
            if (ok) {
                DialogHelper.showInfo(getWindow(), "导出成功", "共导出 " + logs.size() + " 条记录\n" + path);
            } else {
                DialogHelper.showWarning(getWindow(), "导出失败", "写入 Excel 文件失败");
            }
        } catch (Exception e) {
            log.error("导出操作日志失败", e);
            DialogHelper.showWarning(getWindow(), "导出失败", e.getMessage());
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

    public void onBack() {
        ViewNavigator.show(MainView.class);
    }

    private void loadPage(int pageNum) {
        if (!permissionInterceptor.hasPermission("OPERATE_LOG")) {
            DialogHelper.showWarning(getWindow(), "权限不足", "您没有查看操作日志的权限");
            return;
        }
        try {
            IPage<OperateLog> page = operateLogService.pageQuery(
                    txtUsername.getText(),
                    txtModule.getText(),
                    parseStatus(),
                    resolveStartTime(),
                    resolveEndTime(),
                    pageNum,
                    PAGE_SIZE
            );
            currentPage = (int) page.getCurrent();
            totalPages = page.getPages() == 0 ? 1 : page.getPages();
            tblLogs.setItems(FXCollections.observableArrayList(page.getRecords()));
            lblPageInfo.setText(String.format("第 %d / %d 页，共 %d 条", currentPage, totalPages, page.getTotal()));
        } catch (Exception e) {
            log.error("加载操作日志失败", e);
            DialogHelper.showWarning(getWindow(), "错误", "加载操作日志失败");
        }
    }

    private boolean validateDateRange() {
        LocalDate start = dpStartDate.getValue();
        LocalDate end = dpEndDate.getValue();
        if (start != null && end != null && start.isAfter(end)) {
            DialogHelper.showWarning(getWindow(), "提示", "开始日期不能晚于结束日期");
            return false;
        }
        return true;
    }

    private LocalDateTime resolveStartTime() {
        LocalDate start = dpStartDate.getValue();
        return start == null ? null : DateUtil.startOfDay(start);
    }

    private LocalDateTime resolveEndTime() {
        LocalDate end = dpEndDate.getValue();
        return end == null ? null : DateUtil.endOfDay(end);
    }

    private Integer parseStatus() {
        String selected = cmbStatus.getSelectionModel().getSelectedItem();
        if ("成功".equals(selected)) {
            return 1;
        }
        if ("失败".equals(selected)) {
            return 0;
        }
        return null;
    }

    private void showDetail(OperateLog logItem) {
        StringBuilder sb = new StringBuilder();
        sb.append("用户：").append(nullToEmpty(logItem.getUsername())).append("\n");
        sb.append("模块：").append(nullToEmpty(logItem.getModule())).append("\n");
        sb.append("类型：").append(nullToEmpty(logItem.getOperateType())).append("\n");
        sb.append("方法：").append(nullToEmpty(logItem.getMethod())).append("\n");
        sb.append("IP：").append(nullToEmpty(logItem.getIp())).append("\n");
        sb.append("耗时：").append(logItem.getCostTime() == null ? "-" : logItem.getCostTime() + " ms").append("\n");
        if (logItem.getRequestParam() != null && !logItem.getRequestParam().isEmpty()) {
            sb.append("\n请求参数：\n").append(logItem.getRequestParam());
        }
        if (logItem.getErrorMsg() != null && !logItem.getErrorMsg().isEmpty()) {
            sb.append("\n\n错误信息：\n").append(logItem.getErrorMsg());
        }
        DialogHelper.showInfo(getWindow(), "日志详情", sb.toString());
    }

    private Window getWindow() {
        return tblLogs.getScene() != null ? tblLogs.getScene().getWindow() : null;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
