package io.javafxboot.ctrl;

import com.alibaba.fastjson.JSON;
import io.javafxboot.config.PermissionInterceptor;
import io.javafxboot.toolbox.model.ApiTestResult;
import io.javafxboot.toolbox.service.ToolboxService;
import io.javafxboot.util.DialogHelper;
import io.javafxboot.util.ViewNavigator;
import io.javafxboot.view.MainView;
import de.felixroske.jfxsupport.FXMLController;
import javafx.concurrent.Task;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;

@Slf4j
@FXMLController
public class ToolboxCtrl implements Initializable {

    @Autowired
    private ToolboxService toolboxService;

    @Autowired
    private PermissionInterceptor permissionInterceptor;

    @FXML
    private TabPane tabPane;
    @FXML
    private TextArea txtJsonInput;
    @FXML
    private TextArea txtJsonOutput;
    @FXML
    private TreeView<String> treeJson;
    @FXML
    private ComboBox<String> cmbHttpMethod;
    @FXML
    private TextField txtApiUrl;
    @FXML
    private TextArea txtApiHeaders;
    @FXML
    private TextArea txtApiBody;
    @FXML
    private TextArea txtApiRespHeaders;
    @FXML
    private TextArea txtApiRespBody;
    @FXML
    private Label lblApiStatus;
    @FXML
    private ComboBox<String> cmbCodecOp;
    @FXML
    private TextField txtCodecKey;
    @FXML
    private TextArea txtCodecInput;
    @FXML
    private TextArea txtCodecOutput;
    @FXML
    private TextArea txtQrContent;
    @FXML
    private Spinner<Integer> spQrSize;
    @FXML
    private Label lblQrLogo;
    @FXML
    private TextArea txtQrDecode;
    @FXML
    private ImageView imgQrPreview;

    private File qrLogoFile;
    private BufferedImage lastQrImage;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cmbHttpMethod.setItems(FXCollections.observableArrayList("GET", "POST", "PUT", "DELETE", "PATCH", "HEAD"));
        cmbHttpMethod.getSelectionModel().selectFirst();
        txtApiHeaders.setText("Accept: application/json");

        cmbCodecOp.setItems(FXCollections.observableArrayList(toolboxService.listCodecOperations()));
        cmbCodecOp.getSelectionModel().selectFirst();
        cmbCodecOp.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) ->
                txtCodecKey.setDisable(!toolboxService.needsSecretKey(newVal)));

        SpinnerValueFactory<Integer> sizeFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(120, 800, 280, 20);
        spQrSize.setValueFactory(sizeFactory);
        spQrSize.setEditable(true);
    }

    public void onBack() {
        ViewNavigator.show(MainView.class);
    }

    public void onJsonFormat() {
        try {
            txtJsonOutput.setText(toolboxService.formatJson(txtJsonInput.getText()));
        } catch (Exception e) {
            DialogHelper.showWarning(getWindow(), "JSON 错误", e.getMessage());
        }
    }

    public void onJsonValidate() {
        try {
            toolboxService.validateJson(txtJsonInput.getText());
            DialogHelper.showInfo(getWindow(), "校验通过", "JSON 格式正确");
        } catch (Exception e) {
            DialogHelper.showWarning(getWindow(), "JSON 错误", e.getMessage());
        }
    }

    public void onJsonToTree() {
        try {
            treeJson.setRoot(toolboxService.buildJsonTree(txtJsonInput.getText()));
            treeJson.setShowRoot(true);
        } catch (Exception e) {
            DialogHelper.showWarning(getWindow(), "JSON 错误", e.getMessage());
        }
    }

    public void onJsonCompress() {
        try {
            Object parsed = JSON.parse(txtJsonInput.getText().trim());
            txtJsonOutput.setText(JSON.toJSONString(parsed));
        } catch (Exception e) {
            DialogHelper.showWarning(getWindow(), "JSON 错误", e.getMessage());
        }
    }

    public void onApiSend() {
        if (!permissionInterceptor.checkPermission("TOOLBOX")) {
            return;
        }
        String url = txtApiUrl.getText() == null ? "" : txtApiUrl.getText().trim();
        if (url.isEmpty()) {
            DialogHelper.showWarning(getWindow(), "提示", "请输入 URL");
            return;
        }
        String method = cmbHttpMethod.getSelectionModel().getSelectedItem();
        lblApiStatus.setText("请求中...");
        Task<ApiTestResult> task = new Task<ApiTestResult>() {
            @Override
            protected ApiTestResult call() {
                return toolboxService.sendHttpRequest(
                        method,
                        url,
                        toolboxService.parseHeaders(txtApiHeaders.getText()),
                        txtApiBody.getText());
            }
        };
        task.setOnSucceeded(e -> {
            ApiTestResult result = task.getValue();
            if (!result.isSuccess()) {
                lblApiStatus.setText("请求失败");
                txtApiRespHeaders.clear();
                txtApiRespBody.setText(result.getErrorMessage());
                return;
            }
            lblApiStatus.setText("HTTP " + result.getStatusCode() + " · 耗时 " + result.getCostMs() + " ms");
            txtApiRespHeaders.setText(result.getResponseHeaders());
            txtApiRespBody.setText(result.getResponseBody());
        });
        task.setOnFailed(e -> {
            lblApiStatus.setText("请求失败");
            DialogHelper.showWarning(getWindow(), "请求失败", task.getException().getMessage());
        });
        new Thread(task).start();
    }

    public void onCodecTransform() {
        try {
            String op = cmbCodecOp.getSelectionModel().getSelectedItem();
            txtCodecOutput.setText(toolboxService.transformText(op, txtCodecInput.getText(), txtCodecKey.getText()));
        } catch (Exception e) {
            DialogHelper.showWarning(getWindow(), "转换失败", e.getMessage());
        }
    }

    public void onCodecSwap() {
        txtCodecInput.setText(txtCodecOutput.getText());
    }

    public void onQrPickLogo() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("选择 Logo 图片");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("图片", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File file = chooser.showOpenDialog(getWindow());
        if (file != null) {
            qrLogoFile = file;
            lblQrLogo.setText(file.getName());
        }
    }

    public void onQrGenerate() {
        try {
            int size = spQrSize.getValue() == null ? 280 : spQrSize.getValue();
            lastQrImage = toolboxService.generateQrCode(txtQrContent.getText(), size, qrLogoFile);
            WritableImage fxImage = SwingFXUtils.toFXImage(lastQrImage, null);
            imgQrPreview.setImage(fxImage);
        } catch (Exception e) {
            log.error("生成二维码失败", e);
            DialogHelper.showWarning(getWindow(), "生成失败", e.getMessage());
        }
    }

    public void onQrSave() {
        if (lastQrImage == null) {
            DialogHelper.showWarning(getWindow(), "提示", "请先生成二维码");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("保存二维码");
        chooser.setInitialFileName("qrcode.png");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG", "*.png"));
        File file = chooser.showSaveDialog(getWindow());
        if (file != null) {
            try {
                ImageIO.write(lastQrImage, "png", file);
                DialogHelper.showInfo(getWindow(), "保存成功", file.getAbsolutePath());
            } catch (Exception e) {
                DialogHelper.showWarning(getWindow(), "保存失败", e.getMessage());
            }
        }
    }

    public void onQrDecode() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("选择二维码图片");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("图片", "*.png", "*.jpg", "*.jpeg", "*.bmp"));
        File file = chooser.showOpenDialog(getWindow());
        if (file == null) {
            return;
        }
        try {
            txtQrDecode.setText(toolboxService.decodeQrCode(file));
            BufferedImage image = ImageIO.read(file);
            if (image != null) {
                imgQrPreview.setImage(SwingFXUtils.toFXImage(image, null));
            }
        } catch (Exception e) {
            DialogHelper.showWarning(getWindow(), "解析失败", e.getMessage());
        }
    }

    private Window getWindow() {
        return tabPane != null && tabPane.getScene() != null ? tabPane.getScene().getWindow() : null;
    }
}
