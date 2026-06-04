package io.javafxboot.ctrl;

import de.felixroske.jfxsupport.AbstractJavaFxApplicationSupport;
import de.felixroske.jfxsupport.FXMLController;
import io.javafxboot.config.theme.ThemeManager;
import io.javafxboot.config.theme.ThemeMode;
import io.javafxboot.config.theme.ThemePreferences;
import io.javafxboot.util.DialogHelper;
import io.javafxboot.util.ViewNavigator;
import io.javafxboot.view.MainView;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.Window;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;

@Slf4j
@FXMLController
public class ThemeSettingsCtrl implements Initializable {

    @Autowired
    private ThemeManager themeManager;

    @FXML
    private ComboBox<String> cmbThemeMode;
    @FXML
    private CheckBox chkMaterial;
    @FXML
    private ColorPicker cpPrimary;
    @FXML
    private ColorPicker cpAccent;
    @FXML
    private ColorPicker cpBackground;
    @FXML
    private ColorPicker cpSurface;
    @FXML
    private Spinner<Double> spUiScale;
    @FXML
    private Label lblHint;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cmbThemeMode.setItems(FXCollections.observableArrayList("暗色", "亮色", "自定义"));
        spUiScale.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0, 2.5, 0, 0.25));

        ThemePreferences prefs = themeManager.getPreferences();
        switch (prefs.getMode()) {
            case LIGHT:
                cmbThemeMode.getSelectionModel().select("亮色");
                break;
            case CUSTOM:
                cmbThemeMode.getSelectionModel().select("自定义");
                break;
            default:
                cmbThemeMode.getSelectionModel().select("暗色");
        }
        chkMaterial.setSelected(prefs.isMaterialStyle());
        cpPrimary.setValue(Color.web(prefs.getPrimaryColor()));
        cpAccent.setValue(Color.web(prefs.getAccentColor()));
        cpBackground.setValue(Color.web(prefs.getBackgroundColor()));
        cpSurface.setValue(Color.web(prefs.getSurfaceColor()));
        spUiScale.getValueFactory().setValue(prefs.getUiScale());

        cmbThemeMode.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> updateCustomPanelState());
        updateCustomPanelState();
    }

    public void onApply() {
        ThemePreferences prefs = buildPreferences();
        themeManager.updatePreferences(prefs);
        Stage stage = AbstractJavaFxApplicationSupport.getStage();
        if (stage != null && stage.getScene() != null) {
            themeManager.applyToScene(stage.getScene());
        }
        if (prefs.getUiScale() > 0) {
            lblHint.setText("主题已保存。UI 缩放变更需重启应用后生效。");
        } else {
            lblHint.setText("主题已保存并应用。");
        }
        DialogHelper.showInfo(getWindow(), "主题", "外观设置已保存并应用。");
    }

    public void onReset() {
        themeManager.resetToDefaults();
        ThemePreferences prefs = themeManager.getPreferences();
        cmbThemeMode.getSelectionModel().select("暗色");
        chkMaterial.setSelected(prefs.isMaterialStyle());
        cpPrimary.setValue(Color.web(prefs.getPrimaryColor()));
        cpAccent.setValue(Color.web(prefs.getAccentColor()));
        cpBackground.setValue(Color.web(prefs.getBackgroundColor()));
        cpSurface.setValue(Color.web(prefs.getSurfaceColor()));
        spUiScale.getValueFactory().setValue(0D);
        onApply();
    }

    public void onPreview() {
        Stage stage = AbstractJavaFxApplicationSupport.getStage();
        if (stage != null && stage.getScene() != null) {
            themeManager.applyTemporary(buildPreferences(), stage.getScene());
            lblHint.setText("已预览（未保存）。满意后请点击「保存并应用」。");
        }
    }

    public void onBack() {
        ViewNavigator.show(MainView.class);
    }

    private ThemePreferences buildPreferences() {
        ThemePreferences prefs = new ThemePreferences();
        String mode = cmbThemeMode.getSelectionModel().getSelectedItem();
        if ("亮色".equals(mode)) {
            prefs.setMode(ThemeMode.LIGHT);
        } else if ("自定义".equals(mode)) {
            prefs.setMode(ThemeMode.CUSTOM);
        } else {
            prefs.setMode(ThemeMode.DARK);
        }
        prefs.setMaterialStyle(chkMaterial.isSelected());
        prefs.setPrimaryColor(toHex(cpPrimary.getValue()));
        prefs.setAccentColor(toHex(cpAccent.getValue()));
        prefs.setBackgroundColor(toHex(cpBackground.getValue()));
        prefs.setSurfaceColor(toHex(cpSurface.getValue()));
        Double scale = spUiScale.getValue();
        prefs.setUiScale(scale == null ? 0 : scale);
        return prefs;
    }

    private void updateCustomPanelState() {
        boolean custom = "自定义".equals(cmbThemeMode.getSelectionModel().getSelectedItem());
        cpPrimary.setDisable(!custom);
        cpAccent.setDisable(!custom);
        cpBackground.setDisable(!custom);
        cpSurface.setDisable(!custom);
    }

    private ThemePreferences copy(ThemePreferences source) {
        ThemePreferences copy = new ThemePreferences();
        copy.setMode(source.getMode());
        copy.setMaterialStyle(source.isMaterialStyle());
        copy.setPrimaryColor(source.getPrimaryColor());
        copy.setAccentColor(source.getAccentColor());
        copy.setBackgroundColor(source.getBackgroundColor());
        copy.setSurfaceColor(source.getSurfaceColor());
        copy.setUiScale(source.getUiScale());
        return copy;
    }

    private String toHex(Color color) {
        if (color == null) {
            return "#000000";
        }
        return String.format("#%02x%02x%02x",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }

    private Window getWindow() {
        return cmbThemeMode.getScene() != null ? cmbThemeMode.getScene().getWindow() : null;
    }
}
