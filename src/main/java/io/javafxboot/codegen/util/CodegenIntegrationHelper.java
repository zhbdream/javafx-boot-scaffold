package io.javafxboot.codegen.util;

import io.javafxboot.codegen.model.TableMeta;
import io.javafxboot.util.DialogHelper;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.List;

public final class CodegenIntegrationHelper {

    private CodegenIntegrationHelper() {
    }

    public static void showWizard(Window owner, TableMeta table, boolean permissionRegistered, String guide) {
        TextArea area = new TextArea(guide);
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefRowCount(18);
        area.setPrefWidth(560);

        String title = permissionRegistered ? "集成向导 · 权限已注册" : "集成向导";
        String subtitle = table.getModuleName() + "（" + table.getPermissionCode() + "）";
        VBox body = new VBox(8, area);
        body.setPrefWidth(580);
        DialogHelper.showDetail(owner, title, subtitle, body);
    }

    public static void showBatchSummary(Window owner, List<String> registeredCodes, int fileCount) {
        StringBuilder sb = new StringBuilder();
        sb.append("共生成 ").append(fileCount).append(" 个文件\n\n");
        if (registeredCodes.isEmpty()) {
            sb.append("未勾选自动注册权限，请查看各表 integration 说明。\n");
        } else {
            sb.append("已自动注册权限 ").append(registeredCodes.size()).append(" 个：\n");
            for (String code : registeredCodes) {
                sb.append("  · ").append(code).append("\n");
            }
            sb.append("\n请将 Main.fxml / MainCtrl 按 integration 说明补充菜单后 Rebuild。\n");
        }
        DialogHelper.showInfo(owner, "批量生成完成", sb.toString());
    }
}
