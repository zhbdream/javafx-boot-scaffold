package io.javafxboot.ctrl;

import io.javafxboot.config.PermissionInterceptor;
import io.javafxboot.entity.SshServer;
import io.javafxboot.entity.SshServerGroup;
import io.javafxboot.exception.BusinessException;
import io.javafxboot.exception.GlobalExceptionHandler;
import io.javafxboot.ssh.model.PortScanResult;
import io.javafxboot.ssh.model.ServerMetrics;
import io.javafxboot.ssh.model.SshExecResult;
import io.javafxboot.ssh.service.*;
import io.javafxboot.ssh.util.TerminalTextUtil;
import io.javafxboot.util.DialogHelper;
import io.javafxboot.util.ViewNavigator;
import io.javafxboot.view.MainView;
import de.felixroske.jfxsupport.FXMLController;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.Duration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Slf4j
@FXMLController
public class SshOpsCtrl implements Initializable {

    @Autowired
    private SshServerGroupService sshServerGroupService;
    @Autowired
    private SshServerService sshServerService;
    @Autowired
    private SshConnectionService sshConnectionService;
    @Autowired
    private SshMonitorService sshMonitorService;
    @Autowired
    private PortScanService portScanService;
    @Autowired
    private PermissionInterceptor permissionInterceptor;
    @Autowired
    private GlobalExceptionHandler exceptionHandler;

    @FXML private TabPane mainTabPane;
    @FXML private TableView<SshServerGroup> tblGroups;
    @FXML private TableColumn<SshServerGroup, String> colGroupName;
    @FXML private TableColumn<SshServerGroup, String> colGroupStatus;
    @FXML private TextField txtServerKeyword;
    @FXML private TableView<SshServer> tblServers;
    @FXML private TableColumn<SshServer, String> colServerName;
    @FXML private TableColumn<SshServer, String> colServerGroup;
    @FXML private TableColumn<SshServer, String> colServerHost;
    @FXML private TableColumn<SshServer, String> colServerPort;
    @FXML private TableColumn<SshServer, String> colServerUser;
    @FXML private TableColumn<SshServer, String> colServerAuth;
    @FXML private TableColumn<SshServer, String> colServerStatus;

    @FXML private ComboBox<SshServer> cmbTerminalServer;
    @FXML private TabPane terminalTabPane;

    @FXML private ComboBox<SshServerGroup> cmbBatchGroup;
    @FXML private TableView<ServerSelectRow> tblBatchServers;
    @FXML private TableColumn<ServerSelectRow, Boolean> colBatchSelect;
    @FXML private TableColumn<ServerSelectRow, String> colBatchName;
    @FXML private TableColumn<ServerSelectRow, String> colBatchHost;
    @FXML private TableColumn<ServerSelectRow, String> colBatchUser;
    @FXML private TextArea txtBatchCommand;
    @FXML private Label lblBatchStatus;
    @FXML private TableView<SshExecResult> tblBatchResults;
    @FXML private TableColumn<SshExecResult, String> colBatchResultServer;
    @FXML private TableColumn<SshExecResult, String> colBatchResultHost;
    @FXML private TableColumn<SshExecResult, String> colBatchResultStatus;
    @FXML private TableColumn<SshExecResult, String> colBatchResultCost;
    @FXML private TableColumn<SshExecResult, String> colBatchResultOutput;

    @FXML private ComboBox<SshServerGroup> cmbMonitorGroup;
    @FXML private TableView<ServerSelectRow> tblMonitorServers;
    @FXML private TableColumn<ServerSelectRow, Boolean> colMonitorSelect;
    @FXML private TableColumn<ServerSelectRow, String> colMonitorName;
    @FXML private TableColumn<ServerSelectRow, String> colMonitorHost;
    @FXML private CheckBox chkMonitorAuto;
    @FXML private Spinner<Integer> spMonitorInterval;
    @FXML private Label lblMonitorStatus;
    @FXML private TableView<ServerMetrics> tblMonitorMetrics;
    @FXML private TableColumn<ServerMetrics, String> colMetricServer;
    @FXML private TableColumn<ServerMetrics, String> colMetricHost;
    @FXML private TableColumn<ServerMetrics, String> colMetricCpu;
    @FXML private TableColumn<ServerMetrics, String> colMetricMem;
    @FXML private TableColumn<ServerMetrics, String> colMetricDisk;
    @FXML private TableColumn<ServerMetrics, String> colMetricLoad;
    @FXML private TableColumn<ServerMetrics, String> colMetricDetail;

    @FXML private ComboBox<SshServerGroup> cmbPortGroup;
    @FXML private TableView<ServerSelectRow> tblPortServers;
    @FXML private TableColumn<ServerSelectRow, Boolean> colPortSelect;
    @FXML private TableColumn<ServerSelectRow, String> colPortName;
    @FXML private TableColumn<ServerSelectRow, String> colPortHost;
    @FXML private TextField txtPortList;
    @FXML private ComboBox<String> cmbPortPreset;
    @FXML private CheckBox chkPortViaSsh;
    @FXML private Label lblPortStatus;
    @FXML private TableView<PortScanResult> tblPortResults;
    @FXML private TableColumn<PortScanResult, String> colPortResultServer;
    @FXML private TableColumn<PortScanResult, String> colPortResultHost;
    @FXML private TableColumn<PortScanResult, String> colPortResultPort;
    @FXML private TableColumn<PortScanResult, String> colPortResultOpen;
    @FXML private TableColumn<PortScanResult, String> colPortResultDetail;

    private Timeline monitorTimeline;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupGroupTable();
        setupServerTable();
        setupBatchTable();
        setupMonitorTable();
        setupPortTable();
        setupGroupCombo(cmbBatchGroup, this::reloadBatchServers);
        setupGroupCombo(cmbMonitorGroup, this::reloadMonitorServers);
        setupGroupCombo(cmbPortGroup, this::reloadPortServers);

        spMonitorInterval.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(5, 300, 30, 5));
        spMonitorInterval.setEditable(true);
        chkMonitorAuto.selectedProperty().addListener((obs, oldVal, newVal) -> toggleMonitorAuto(newVal));

        cmbPortPreset.setItems(FXCollections.observableArrayList(
                "Web 80,443",
                "MySQL 3306",
                "Redis 6379",
                "应用 3000-3010",
                "全常用 22,80,443,3306,6379,8080,3001"));
        cmbPortPreset.setOnAction(e -> applyPortPreset());

        try {
            loadGroups();
            loadServers(null);
            reloadTerminalServers();
            reloadBatchServers();
            reloadMonitorServers();
            reloadPortServers();
        } catch (Exception e) {
            log.error("运维中心数据加载失败", e);
            Platform.runLater(() -> DialogHelper.showWarning(getWindow(), "数据加载失败",
                    "SSH 运维表可能尚未初始化，请重启应用后再试。\n\n" + e.getMessage()));
        }

        tblGroups.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, group) ->
                loadServers(group == null ? null : group.getId()));
    }

    public void onBack() {
        stopMonitorAuto();
        closeAllTerminalTabs();
        ViewNavigator.show(MainView.class);
    }

    // ---------- 分组管理 ----------

    public void onAddGroup() {
        showGroupDialog(null);
    }

    public void onEditGroup() {
        SshServerGroup selected = tblGroups.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择分组");
            return;
        }
        showGroupDialog(selected);
    }

    public void onDeleteGroup() {
        SshServerGroup selected = tblGroups.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择分组");
            return;
        }
        if (!DialogHelper.showConfirm(getWindow(), "确认删除", "确定删除分组 [" + selected.getGroupName() + "] 吗？")) {
            return;
        }
        try {
            sshServerGroupService.deleteGroup(selected.getId());
            loadGroups();
            loadServers(null);
            reloadAllServerLists();
            DialogHelper.showInfo(getWindow(), "成功", "分组已删除");
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
        }
    }

    // ---------- 服务器管理 ----------

    public void onSearchServers() {
        SshServerGroup group = tblGroups.getSelectionModel().getSelectedItem();
        loadServers(group == null ? null : group.getId());
    }

    public void onAddServer() {
        showServerDialog(null);
    }

    public void onEditServer() {
        SshServer selected = tblServers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择服务器");
            return;
        }
        showServerDialog(selected);
    }

    public void onDeleteServer() {
        SshServer selected = tblServers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择服务器");
            return;
        }
        if (!DialogHelper.showConfirm(getWindow(), "确认删除", "确定删除服务器 [" + selected.getName() + "] 吗？")) {
            return;
        }
        try {
            sshServerService.deleteServer(selected.getId());
            loadServers(getSelectedGroupId());
            reloadAllServerLists();
            DialogHelper.showInfo(getWindow(), "成功", "服务器已删除");
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
        }
    }

    public void onTestConnection() {
        SshServer selected = tblServers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择服务器");
            return;
        }
        Task<String> task = new Task<String>() {
            @Override
            protected String call() {
                SshServer server = sshServerService.getServerForConnect(selected.getId());
                return sshConnectionService.testConnection(server);
            }
        };
        task.setOnSucceeded(e -> DialogHelper.showInfo(getWindow(), "连接测试", task.getValue()));
        task.setOnFailed(e -> DialogHelper.showWarning(getWindow(), "连接失败", task.getException().getMessage()));
        new Thread(task).start();
    }

    // ---------- SSH 终端 ----------

    public void onNewTerminalTab() {
        SshServer server = cmbTerminalServer.getSelectionModel().getSelectedItem();
        if (server == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先选择服务器");
            return;
        }
        openTerminalTab(server);
    }

    public void onCloseTerminalTab() {
        Tab tab = terminalTabPane.getSelectionModel().getSelectedItem();
        if (tab != null) {
            closeTerminalTab(tab);
        }
    }

    // ---------- 批量命令 ----------

    public void onBatchSelectAll() {
        tblBatchServers.getItems().forEach(row -> row.setSelected(true));
        tblBatchServers.refresh();
    }

    public void onBatchSelectNone() {
        tblBatchServers.getItems().forEach(row -> row.setSelected(false));
        tblBatchServers.refresh();
    }

    public void onBatchExecute() {
        if (!permissionInterceptor.checkPermission("SSH_OPS")) {
            return;
        }
        String command = txtBatchCommand.getText() == null ? "" : txtBatchCommand.getText().trim();
        if (command.isEmpty()) {
            DialogHelper.showWarning(getWindow(), "提示", "请输入要执行的命令");
            return;
        }
        List<SshServer> servers = getSelectedServers(tblBatchServers);
        if (servers.isEmpty()) {
            DialogHelper.showWarning(getWindow(), "提示", "请至少选择一台服务器");
            return;
        }
        lblBatchStatus.setText("执行中...");
        Task<List<SshExecResult>> task = new Task<List<SshExecResult>>() {
            @Override
            protected List<SshExecResult> call() {
                List<SshExecResult> results = new ArrayList<>();
                for (SshServer server : servers) {
                    SshServer fresh = sshServerService.getServerForConnect(server.getId());
                    results.add(sshConnectionService.execCommand(fresh, command));
                }
                return results;
            }
        };
        task.setOnSucceeded(e -> {
            tblBatchResults.setItems(FXCollections.observableArrayList(task.getValue()));
            lblBatchStatus.setText("完成，共 " + task.getValue().size() + " 台");
        });
        task.setOnFailed(e -> {
            lblBatchStatus.setText("执行失败");
            DialogHelper.showWarning(getWindow(), "批量执行失败", task.getException().getMessage());
        });
        new Thread(task).start();
    }

    // ---------- 资源监控 ----------

    public void onMonitorSelectAll() {
        tblMonitorServers.getItems().forEach(row -> row.setSelected(true));
        tblMonitorServers.refresh();
    }

    public void onMonitorRefresh() {
        List<SshServer> servers = getSelectedServers(tblMonitorServers);
        if (servers.isEmpty()) {
            DialogHelper.showWarning(getWindow(), "提示", "请至少选择一台服务器");
            return;
        }
        lblMonitorStatus.setText("采集中...");
        Task<List<ServerMetrics>> task = new Task<List<ServerMetrics>>() {
            @Override
            protected List<ServerMetrics> call() {
                List<SshServer> fresh = new ArrayList<>();
                for (SshServer s : servers) {
                    fresh.add(sshServerService.getServerForConnect(s.getId()));
                }
                return sshMonitorService.collectMetrics(fresh);
            }
        };
        task.setOnSucceeded(e -> {
            tblMonitorMetrics.setItems(FXCollections.observableArrayList(task.getValue()));
            lblMonitorStatus.setText("采集完成 · " + java.time.LocalDateTime.now().toString().replace('T', ' '));
        });
        task.setOnFailed(e -> {
            lblMonitorStatus.setText("采集失败");
            DialogHelper.showWarning(getWindow(), "采集失败", task.getException().getMessage());
        });
        new Thread(task).start();
    }

    // ---------- 端口检测 ----------

    public void onPortSelectAll() {
        tblPortServers.getItems().forEach(row -> row.setSelected(true));
        tblPortServers.refresh();
    }

    public void onPortSelectNone() {
        tblPortServers.getItems().forEach(row -> row.setSelected(false));
        tblPortServers.refresh();
    }

    public void onPortScan() {
        List<SshServer> servers = getSelectedServers(tblPortServers);
        if (servers.isEmpty()) {
            DialogHelper.showWarning(getWindow(), "提示", "请至少选择一台服务器（需先在「服务器管理」中添加）");
            return;
        }
        List<Integer> ports;
        try {
            ports = portScanService.parsePorts(txtPortList.getText());
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "端口格式错误", exceptionHandler.handleBusinessException(e));
            return;
        }
        boolean viaSsh = chkPortViaSsh.isSelected();
        int total = servers.size() * ports.size();
        lblPortStatus.setText("检测中 0/" + total + " ...");
        Task<List<PortScanResult>> task = new Task<List<PortScanResult>>() {
            @Override
            protected List<PortScanResult> call() {
                List<SshServer> fresh = new ArrayList<>();
                for (SshServer s : servers) {
                    fresh.add(sshServerService.getServerForConnect(s.getId()));
                }
                return portScanService.scanPorts(fresh, ports, viaSsh);
            }
        };
        task.setOnSucceeded(e -> {
            List<PortScanResult> results = task.getValue();
            tblPortResults.setItems(FXCollections.observableArrayList(results));
            long openCount = results.stream().filter(PortScanResult::isOpen).count();
            lblPortStatus.setText(String.format("完成 %d 项 · OPEN %d · CLOSED %d",
                    results.size(), openCount, results.size() - openCount));
        });
        task.setOnFailed(e -> {
            lblPortStatus.setText("检测失败");
            DialogHelper.showWarning(getWindow(), "端口检测失败", task.getException().getMessage());
        });
        new Thread(task).start();
    }

    private void applyPortPreset() {
        String preset = cmbPortPreset.getSelectionModel().getSelectedItem();
        if (preset == null || preset.isEmpty()) {
            return;
        }
        int spaceIdx = preset.indexOf(' ');
        if (spaceIdx > 0 && spaceIdx < preset.length() - 1) {
            txtPortList.setText(preset.substring(spaceIdx + 1).trim());
        }
    }

    // ---------- 内部逻辑 ----------

    private void setupGroupTable() {
        colGroupName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGroupName()));
        colGroupStatus.setCellValueFactory(data -> {
            Integer status = data.getValue().getStatus();
            return new SimpleStringProperty(status != null && status == 1 ? "启用" : "禁用");
        });
    }

    private void setupServerTable() {
        colServerName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        colServerGroup.setCellValueFactory(data -> new SimpleStringProperty(nullToEmpty(data.getValue().getGroupName())));
        colServerHost.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getHost()));
        colServerPort.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getPort())));
        colServerUser.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUsername()));
        colServerAuth.setCellValueFactory(data -> new SimpleStringProperty(formatAuthType(data.getValue().getAuthType())));
        colServerStatus.setCellValueFactory(data -> {
            Integer status = data.getValue().getStatus();
            return new SimpleStringProperty(status != null && status == 1 ? "启用" : "禁用");
        });
    }

    private void setupBatchTable() {
        colBatchSelect.setCellValueFactory(data -> data.getValue().selectedProperty());
        setupCheckBoxColumn(colBatchSelect);
        colBatchName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getServer().getName()));
        colBatchHost.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getServer().getHost()));
        colBatchUser.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getServer().getUsername()));
        colBatchResultServer.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getServerName()));
        colBatchResultHost.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getHost()));
        colBatchResultStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().isSuccess() ? "成功" : "失败"));
        colBatchResultCost.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getCostMs())));
        colBatchResultOutput.setCellValueFactory(data -> new SimpleStringProperty(truncate(data.getValue().getOutput(), 200)));
    }

    private void setupMonitorTable() {
        colMonitorSelect.setCellValueFactory(data -> data.getValue().selectedProperty());
        setupCheckBoxColumn(colMonitorSelect);
        colMonitorName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getServer().getName()));
        colMonitorHost.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getServer().getHost()));
        colMetricServer.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getServerName()));
        colMetricHost.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getHost()));
        colMetricCpu.setCellValueFactory(data -> new SimpleStringProperty(formatPercent(data.getValue().getCpuUsagePercent())));
        colMetricMem.setCellValueFactory(data -> new SimpleStringProperty(formatMem(data.getValue())));
        colMetricDisk.setCellValueFactory(data -> new SimpleStringProperty(formatPercent(data.getValue().getDiskUsagePercent())));
        colMetricLoad.setCellValueFactory(data -> new SimpleStringProperty(nullToEmpty(data.getValue().getLoadAverage())));
        colMetricDetail.setCellValueFactory(data -> new SimpleStringProperty(nullToEmpty(data.getValue().getDiskDetail())));
    }

    private void setupPortTable() {
        colPortSelect.setCellValueFactory(data -> data.getValue().selectedProperty());
        setupCheckBoxColumn(colPortSelect);
        colPortName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getServer().getName()));
        colPortHost.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getServer().getHost()));
        colPortResultServer.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getServerName()));
        colPortResultHost.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getHost()));
        colPortResultPort.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getPort())));
        colPortResultOpen.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().isOpen() ? "OPEN" : "CLOSED"));
        colPortResultDetail.setCellValueFactory(data -> new SimpleStringProperty(nullToEmpty(data.getValue().getDetail())));
    }

    private void setupCheckBoxColumn(TableColumn<ServerSelectRow, Boolean> column) {
        column.setCellFactory(col -> new TableCell<ServerSelectRow, Boolean>() {
            private final CheckBox checkBox = new CheckBox();
            {
                checkBox.setOnAction(e -> {
                    ServerSelectRow row = getTableView().getItems().get(getIndex());
                    if (row != null) {
                        row.setSelected(checkBox.isSelected());
                    }
                });
            }

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }
                ServerSelectRow row = getTableView().getItems().get(getIndex());
                checkBox.setSelected(row != null && row.isSelected());
                setGraphic(checkBox);
            }
        });
    }

    private void setupGroupCombo(ComboBox<SshServerGroup> combo, Runnable onChange) {
        combo.setCellFactory(param -> new ListCell<SshServerGroup>() {
            @Override
            protected void updateItem(SshServerGroup item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "全部分组" : item.getGroupName());
            }
        });
        combo.setButtonCell(new ListCell<SshServerGroup>() {
            @Override
            protected void updateItem(SshServerGroup item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "全部分组" : item.getGroupName());
            }
        });
        combo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> onChange.run());
    }

    private void loadGroups() {
        tblGroups.setItems(FXCollections.observableArrayList(sshServerGroupService.listAllGroups()));
        refreshGroupCombos();
    }

    private void refreshGroupCombos() {
        List<SshServerGroup> groups = sshServerGroupService.listAllGroups();
        for (ComboBox<SshServerGroup> combo : new ComboBox[]{cmbBatchGroup, cmbMonitorGroup, cmbPortGroup}) {
            SshServerGroup selected = combo.getSelectionModel().getSelectedItem();
            combo.getItems().clear();
            combo.getItems().add(null);
            combo.getItems().addAll(groups);
            combo.getSelectionModel().select(selected);
        }
    }

    private void loadServers(Long groupId) {
        String keyword = txtServerKeyword.getText();
        tblServers.setItems(FXCollections.observableArrayList(sshServerService.listServers(groupId, keyword)));
    }

    private Long getSelectedGroupId() {
        SshServerGroup group = tblGroups.getSelectionModel().getSelectedItem();
        return group == null ? null : group.getId();
    }

    private void reloadTerminalServers() {
        List<SshServer> servers = sshServerService.listEnabledServers(null);
        cmbTerminalServer.setItems(FXCollections.observableArrayList(servers));
        cmbTerminalServer.setCellFactory(param -> new ListCell<SshServer>() {
            @Override
            protected void updateItem(SshServer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getName() + " (" + item.getHost() + ")");
            }
        });
        cmbTerminalServer.setButtonCell(new ListCell<SshServer>() {
            @Override
            protected void updateItem(SshServer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getName() + " (" + item.getHost() + ")");
            }
        });
    }

    private void reloadBatchServers() {
        reloadSelectTable(tblBatchServers, cmbBatchGroup);
    }

    private void reloadMonitorServers() {
        reloadSelectTable(tblMonitorServers, cmbMonitorGroup);
    }

    private void reloadPortServers() {
        reloadSelectTable(tblPortServers, cmbPortGroup);
        // 默认全选，方便批量检测
        tblPortServers.getItems().forEach(row -> row.setSelected(true));
        tblPortServers.refresh();
    }

    private void reloadSelectTable(TableView<ServerSelectRow> table, ComboBox<SshServerGroup> groupCombo) {
        SshServerGroup group = groupCombo.getSelectionModel().getSelectedItem();
        Long groupId = group == null ? null : group.getId();
        List<SshServer> servers = sshServerService.listEnabledServers(groupId);
        List<ServerSelectRow> rows = servers.stream().map(ServerSelectRow::new).collect(Collectors.toList());
        table.setItems(FXCollections.observableArrayList(rows));
    }

    private void reloadAllServerLists() {
        reloadTerminalServers();
        reloadBatchServers();
        reloadMonitorServers();
        reloadPortServers();
    }

    private List<SshServer> getSelectedServers(TableView<ServerSelectRow> table) {
        return table.getItems().stream()
                .filter(ServerSelectRow::isSelected)
                .map(ServerSelectRow::getServer)
                .collect(Collectors.toList());
    }

    private void showGroupDialog(SshServerGroup existing) {
        boolean isNew = existing == null;
        TextField name = new TextField(isNew ? "" : existing.getGroupName());
        TextArea desc = new TextArea(isNew ? "" : nullToEmpty(existing.getDescription()));
        desc.setPrefRowCount(3);
        Spinner<Integer> sort = new Spinner<>(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 999, isNew ? 0 : existing.getSortOrder()));
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList("启用", "禁用"));
        status.getSelectionModel().select(isNew || existing.getStatus() == null || existing.getStatus() == 1 ? 0 : 1);

        GridPane grid = formGrid(
                field("分组名称", name),
                field("描述", desc),
                field("排序", sort),
                field("状态", status));

        VBox formBody = new VBox(grid);
        Optional<Boolean> saved = DialogHelper.showForm(getWindow(),
                isNew ? "新增分组" : "编辑分组",
                isNew ? "创建服务器分组" : "修改分组 " + existing.getGroupName(),
                formBody,
                () -> {
                    if (name.getText().trim().isEmpty()) {
                        DialogHelper.showWarning(getWindow(), "提示", "分组名称不能为空");
                        return false;
                    }
                    return true;
                });

        if (!saved.isPresent() || !saved.get()) {
            return;
        }
        try {
            SshServerGroup group = isNew ? new SshServerGroup() : existing;
            group.setGroupName(name.getText().trim());
            group.setDescription(desc.getText());
            group.setSortOrder(sort.getValue());
            group.setStatus("启用".equals(status.getValue()) ? 1 : 0);
            if (isNew) {
                sshServerGroupService.createGroup(group);
            } else {
                sshServerGroupService.updateGroup(group);
            }
            loadGroups();
            reloadAllServerLists();
            DialogHelper.showInfo(getWindow(), "成功", isNew ? "分组已创建" : "分组已更新");
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
        }
    }

    private void showServerDialog(SshServer existing) {
        boolean isNew = existing == null;
        List<SshServerGroup> groups = sshServerGroupService.listAllGroups();
        if (groups.isEmpty()) {
            DialogHelper.showWarning(getWindow(), "提示", "请先创建服务器分组");
            return;
        }

        TextField name = new TextField(isNew ? "" : existing.getName());
        ComboBox<SshServerGroup> group = new ComboBox<>(FXCollections.observableArrayList(groups));
        group.setCellFactory(p -> new ListCell<SshServerGroup>() {
            @Override
            protected void updateItem(SshServerGroup item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getGroupName());
            }
        });
        group.setButtonCell(new ListCell<SshServerGroup>() {
            @Override
            protected void updateItem(SshServerGroup item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getGroupName());
            }
        });
        if (!isNew && existing.getGroupId() != null) {
            groups.stream().filter(g -> g.getId().equals(existing.getGroupId())).findFirst()
                    .ifPresent(g -> group.getSelectionModel().select(g));
        } else {
            group.getSelectionModel().selectFirst();
        }

        TextField host = new TextField(isNew ? "" : existing.getHost());
        TextField port = new TextField(isNew ? "22" : String.valueOf(existing.getPort()));
        TextField username = new TextField(isNew ? "root" : existing.getUsername());
        ComboBox<String> authType = new ComboBox<>(FXCollections.observableArrayList("密码", "密钥"));
        authType.getSelectionModel().select(!isNew && SshServerService.AUTH_KEY.equals(existing.getAuthType()) ? 1 : 0);
        PasswordField password = new PasswordField();
        password.setPromptText(isNew ? "必填" : "留空则不修改");
        TextArea privateKey = new TextArea();
        privateKey.setPromptText(isNew ? "粘贴 PEM 私钥" : "留空则不修改");
        privateKey.setPrefRowCount(4);
        PasswordField passphrase = new PasswordField();
        passphrase.setPromptText("私钥口令（可选）");
        TextArea remark = new TextArea(isNew ? "" : nullToEmpty(existing.getRemark()));
        remark.setPrefRowCount(2);
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList("启用", "禁用"));
        status.getSelectionModel().select(isNew || existing.getStatus() == null || existing.getStatus() == 1 ? 0 : 1);

        Runnable updateAuthVisibility = () -> {
            boolean keyAuth = authType.getSelectionModel().getSelectedIndex() == 1;
            password.setDisable(keyAuth);
            privateKey.setDisable(!keyAuth);
            passphrase.setDisable(!keyAuth);
        };
        authType.getSelectionModel().selectedIndexProperty().addListener((obs, o, n) -> updateAuthVisibility.run());
        updateAuthVisibility.run();

        GridPane grid = formGrid(
                field("名称", name),
                field("分组", group),
                field("主机", host),
                field("端口", port),
                field("用户名", username),
                field("认证方式", authType),
                field("密码", password),
                field("私钥", privateKey),
                field("私钥口令", passphrase),
                field("备注", remark),
                field("状态", status));

        VBox formBody = new VBox(grid);
        Optional<Boolean> saved = DialogHelper.showForm(getWindow(),
                isNew ? "新增服务器" : "编辑服务器",
                isNew ? "添加 SSH 服务器" : "修改 " + existing.getName(),
                formBody,
                () -> {
                    if (name.getText().trim().isEmpty() || host.getText().trim().isEmpty()
                            || username.getText().trim().isEmpty() || group.getValue() == null) {
                        DialogHelper.showWarning(getWindow(), "提示", "名称、分组、主机、用户名不能为空");
                        return false;
                    }
                    if (isNew && authType.getSelectionModel().getSelectedIndex() == 0
                            && password.getText().trim().isEmpty()) {
                        DialogHelper.showWarning(getWindow(), "提示", "密码不能为空");
                        return false;
                    }
                    if (isNew && authType.getSelectionModel().getSelectedIndex() == 1
                            && privateKey.getText().trim().isEmpty()) {
                        DialogHelper.showWarning(getWindow(), "提示", "私钥不能为空");
                        return false;
                    }
                    return true;
                });

        if (!saved.isPresent() || !saved.get()) {
            return;
        }
        try {
            SshServer server = isNew ? new SshServer() : existing;
            server.setName(name.getText().trim());
            server.setGroupId(group.getValue().getId());
            server.setHost(host.getText().trim());
            server.setPort(Integer.parseInt(port.getText().trim()));
            server.setUsername(username.getText().trim());
            server.setAuthType(authType.getSelectionModel().getSelectedIndex() == 1
                    ? SshServerService.AUTH_KEY : SshServerService.AUTH_PASSWORD);
            server.setRemark(remark.getText());
            server.setStatus("启用".equals(status.getValue()) ? 1 : 0);
            String pwd = password.getText();
            String key = privateKey.getText();
            String phrase = passphrase.getText();
            if (isNew) {
                sshServerService.createServer(server, pwd, key, phrase);
            } else {
                sshServerService.updateServer(server, pwd, key, phrase);
            }
            loadServers(getSelectedGroupId());
            reloadAllServerLists();
            DialogHelper.showInfo(getWindow(), "成功", isNew ? "服务器已创建" : "服务器已更新");
        } catch (BusinessException e) {
            DialogHelper.showWarning(getWindow(), "操作失败", exceptionHandler.handleBusinessException(e));
        } catch (NumberFormatException e) {
            DialogHelper.showWarning(getWindow(), "提示", "端口必须是数字");
        }
    }

    private void openTerminalTab(SshServer server) {
        Tab tab = new Tab(server.getName() + "@" + server.getHost());
        tab.setClosable(true);
        tab.setOnClosed(e -> closeTerminalTab(tab));

        TextArea output = new TextArea();
        output.setEditable(false);
        output.setWrapText(true);
        output.setStyle("-fx-font-family: Consolas, monospace;");
        TextField input = new TextField();
        input.setPromptText("输入命令后按 Enter 发送");

        TerminalContext ctx = new TerminalContext();
        tab.setUserData(ctx);

        input.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                String line = input.getText();
                input.clear();
                sendTerminalInput(ctx, line + "\n");
            }
        });

        VBox box = new VBox(8, output, input);
        VBox.setVgrow(output, Priority.ALWAYS);
        box.setPadding(new Insets(8));
        tab.setContent(box);
        terminalTabPane.getTabs().add(tab);
        terminalTabPane.getSelectionModel().select(tab);

        Task<Void> connectTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                SshServer fresh = sshServerService.getServerForConnect(server.getId());
                ctx.shell = sshConnectionService.openInteractiveShell(fresh);
                ctx.running = true;
                byte[] buffer = new byte[4096];
                java.io.InputStream in = ctx.shell.getInputStream();
                while (ctx.running && ctx.shell.isConnected()) {
                    int len = in.read(buffer);
                    if (len < 0) {
                        break;
                    }
                    if (len > 0) {
                        String chunk = TerminalTextUtil.sanitize(
                                new String(buffer, 0, len, StandardCharsets.UTF_8));
                        if (!chunk.isEmpty()) {
                            String finalChunk = chunk;
                            Platform.runLater(() -> {
                                output.appendText(finalChunk);
                                output.setScrollTop(Double.MAX_VALUE);
                            });
                        }
                    }
                }
                return null;
            }
        };
        connectTask.setOnFailed(e -> Platform.runLater(() -> {
            output.appendText("\n[连接失败] " + connectTask.getException().getMessage() + "\n");
            DialogHelper.showWarning(getWindow(), "终端连接失败", connectTask.getException().getMessage());
        }));
        ctx.readerTask = connectTask;
        new Thread(connectTask).start();
    }

    private void sendTerminalInput(TerminalContext ctx, String text) {
        if (ctx.shell == null || !ctx.shell.isConnected()) {
            return;
        }
        try {
            OutputStream out = ctx.shell.getOutputStream();
            out.write(text.getBytes(StandardCharsets.UTF_8));
            out.flush();
        } catch (IOException e) {
            log.warn("终端输入失败", e);
        }
    }

    private void closeTerminalTab(Tab tab) {
        TerminalContext ctx = (TerminalContext) tab.getUserData();
        if (ctx != null) {
            ctx.running = false;
            if (ctx.readerTask != null) {
                ctx.readerTask.cancel();
            }
            if (ctx.shell != null) {
                sshConnectionService.disconnectQuietly(ctx.shell.getChannel());
            }
        }
        terminalTabPane.getTabs().remove(tab);
    }

    private void closeAllTerminalTabs() {
        new ArrayList<>(terminalTabPane.getTabs()).forEach(this::closeTerminalTab);
    }

    private void toggleMonitorAuto(boolean enabled) {
        stopMonitorAuto();
        if (!enabled) {
            return;
        }
        int seconds = spMonitorInterval.getValue() == null ? 30 : spMonitorInterval.getValue();
        monitorTimeline = new Timeline(new KeyFrame(Duration.seconds(seconds), e -> onMonitorRefresh()));
        monitorTimeline.setCycleCount(Timeline.INDEFINITE);
        monitorTimeline.play();
    }

    private void stopMonitorAuto() {
        if (monitorTimeline != null) {
            monitorTimeline.stop();
            monitorTimeline = null;
        }
    }

    private GridPane formGrid(VBox... rows) {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        for (int i = 0; i < rows.length; i++) {
            grid.add(rows[i], 0, i);
        }
        return grid;
    }

    private VBox field(String label, Control control) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-weight: bold;");
        if (control instanceof TextArea) {
            ((TextArea) control).setPrefWidth(360);
        } else {
            control.setPrefWidth(360);
        }
        return new VBox(4, lbl, control);
    }

    private String formatAuthType(String authType) {
        return SshServerService.AUTH_KEY.equals(authType) ? "密钥" : "密码";
    }

    private String formatPercent(double value) {
        return String.format("%.1f", value);
    }

    private String formatMem(ServerMetrics metrics) {
        if (!metrics.isSuccess()) {
            return metrics.getErrorMessage() == null ? "-" : metrics.getErrorMessage();
        }
        return metrics.getMemUsedMb() + "/" + metrics.getMemTotalMb() + " MB";
    }

    private String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        String oneLine = text.replace('\n', ' ').replace('\r', ' ').trim();
        return oneLine.length() <= max ? oneLine : oneLine.substring(0, max) + "...";
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private Window getWindow() {
        return mainTabPane != null && mainTabPane.getScene() != null ? mainTabPane.getScene().getWindow() : null;
    }

    private static class ServerSelectRow {
        private final SshServer server;
        private final BooleanProperty selected = new SimpleBooleanProperty(false);

        ServerSelectRow(SshServer server) {
            this.server = server;
        }

        SshServer getServer() {
            return server;
        }

        BooleanProperty selectedProperty() {
            return selected;
        }

        boolean isSelected() {
            return selected.get();
        }

        void setSelected(boolean value) {
            selected.set(value);
        }
    }

    private static class TerminalContext {
        private SshConnectionService.ShellSession shell;
        private Task<Void> readerTask;
        private volatile boolean running;
    }
}
