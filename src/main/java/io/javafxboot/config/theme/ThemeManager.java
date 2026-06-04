package io.javafxboot.config.theme;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import io.javafxboot.config.AppConfig;
import javafx.scene.Parent;
import javafx.scene.Scene;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class ThemeManager {

    private static final String CONFIG_DIR = System.getProperty("user.home") + "/.javafx-boot-scaffold";
    private static final File PREFS_FILE = new File(CONFIG_DIR, "theme.json");
    private static final File CUSTOM_CSS_FILE = new File(CONFIG_DIR, "theme-custom.css");

    private static ThemeManager instance;

    @Autowired
    private AppConfig appConfig;

    private ThemePreferences preferences = new ThemePreferences();

    public static ThemeManager getInstance() {
        return instance;
    }

    @PostConstruct
    public void init() {
        instance = this;
        mergeDefaultsFromAppConfig();
        loadPreferences();
        if (preferences.getMode() == ThemeMode.CUSTOM) {
            writeCustomCssFile();
        }
    }

    public static void initHiDpiBeforeLaunch() {
        ThemePreferences prefs = loadPreferencesFromDisk();
        System.setProperty("prism.allowhidpi", "true");
        System.setProperty("prism.lcdtext", "false");
        if (prefs.getUiScale() > 0) {
            String scale = String.valueOf(prefs.getUiScale());
            System.setProperty("glass.win.uiScale", scale);
            System.setProperty("glass.gtk.uiScale", scale);
            System.setProperty("glass.mac.uiScale", scale);
        }
    }

    public ThemePreferences getPreferences() {
        return preferences;
    }

    public void updatePreferences(ThemePreferences newPrefs) {
        this.preferences = newPrefs == null ? new ThemePreferences() : newPrefs;
        if (preferences.getMode() == ThemeMode.CUSTOM) {
            writeCustomCssFile();
        }
        savePreferences();
    }

    public void applyToScene(Scene scene) {
        if (scene == null) {
            return;
        }
        Parent root = scene.getRoot();
        if (root != null) {
            root.getStyleClass().removeAll("theme-dark", "theme-light", "theme-custom");
            switch (preferences.getMode()) {
                case LIGHT:
                    root.getStyleClass().add("theme-light");
                    break;
                case CUSTOM:
                    root.getStyleClass().add("theme-custom");
                    break;
                default:
                    root.getStyleClass().add("theme-dark");
            }
        }

        List<String> sheets = new ArrayList<>();
        sheets.add(resource("/css/bootstrap-style.css"));

        List<String> pageSheets = new ArrayList<>(scene.getStylesheets());
        for (String sheet : pageSheets) {
            if (!isManagedThemeSheet(sheet)) {
                sheets.add(sheet);
            }
        }

        // 主题覆盖层必须在页面 CSS 之后加载，否则 Main/manage/Login 的深色硬编码会盖掉亮色
        if (preferences.getMode() == ThemeMode.LIGHT) {
            sheets.add(resource("/css/themes/theme-light.css"));
        } else if (preferences.getMode() == ThemeMode.DARK) {
            sheets.add(resource("/css/themes/theme-dark.css"));
        }
        if (preferences.isMaterialStyle()) {
            sheets.add(resource("/css/themes/theme-material.css"));
        }
        if (preferences.getMode() == ThemeMode.CUSTOM && CUSTOM_CSS_FILE.exists()) {
            sheets.add(CUSTOM_CSS_FILE.toURI().toString());
        }

        scene.getStylesheets().setAll(sheets);
    }

    public void applyTemporary(ThemePreferences prefs, Scene scene) {
        if (prefs == null) {
            return;
        }
        this.preferences = prefs;
        if (preferences.getMode() == ThemeMode.CUSTOM) {
            writeCustomCssFile();
        }
        applyToScene(scene);
    }

    public void applyDialogScene(Scene scene) {
        applyToScene(scene);
        if (scene != null && !scene.getStylesheets().contains(resource("/css/dialog.css"))) {
            scene.getStylesheets().add(resource("/css/dialog.css"));
        }
    }

    public String dialogCss() {
        return resource("/css/dialog.css");
    }

    private void mergeDefaultsFromAppConfig() {
        if (appConfig == null || appConfig.getTheme() == null) {
            return;
        }
        AppConfig.ThemeProperties theme = appConfig.getTheme();
        if (theme.getMode() != null) {
            preferences.setMode(parseMode(theme.getMode()));
        }
        if (theme.getMaterialStyle() != null) {
            preferences.setMaterialStyle(theme.getMaterialStyle());
        }
        if (StrUtil.isNotBlank(theme.getPrimaryColor())) {
            preferences.setPrimaryColor(theme.getPrimaryColor());
        }
        if (StrUtil.isNotBlank(theme.getAccentColor())) {
            preferences.setAccentColor(theme.getAccentColor());
        }
        if (StrUtil.isNotBlank(theme.getBackgroundColor())) {
            preferences.setBackgroundColor(theme.getBackgroundColor());
        }
        if (StrUtil.isNotBlank(theme.getSurfaceColor())) {
            preferences.setSurfaceColor(theme.getSurfaceColor());
        }
        if (theme.getUiScale() != null) {
            preferences.setUiScale(theme.getUiScale());
        }
    }

    private void loadPreferences() {
        if (!PREFS_FILE.exists()) {
            // 首次启动：持久化 application.yml 中的暗色默认
            savePreferences();
            return;
        }
        ThemePreferences disk = loadPreferencesFromDisk();
        if (disk != null) {
            this.preferences = disk;
        }
    }

    private static ThemePreferences loadPreferencesFromDisk() {
        if (!PREFS_FILE.exists()) {
            return new ThemePreferences();
        }
        try {
            String json = FileUtil.readString(PREFS_FILE, StandardCharsets.UTF_8);
            ThemePreferences prefs = JSON.parseObject(json, ThemePreferences.class);
            return prefs == null ? new ThemePreferences() : prefs;
        } catch (Exception e) {
            return new ThemePreferences();
        }
    }

    private void savePreferences() {
        try {
            FileUtil.mkdir(CONFIG_DIR);
            FileUtil.writeString(JSON.toJSONString(preferences, true), PREFS_FILE, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.warn("保存主题配置失败", e);
        }
    }

    private void writeCustomCssFile() {
        try {
            FileUtil.mkdir(CONFIG_DIR);
            String css = buildCustomCss(preferences);
            FileUtil.writeString(css, CUSTOM_CSS_FILE, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.warn("写入自定义主题 CSS 失败", e);
        }
    }

    private String buildCustomCss(ThemePreferences prefs) {
        String primary = prefs.getPrimaryColor();
        String accent = prefs.getAccentColor();
        String bg = prefs.getBackgroundColor();
        String surface = prefs.getSurfaceColor();
        return ""
                + ".theme-custom.root, .theme-custom .app-root, .theme-custom .login-root, .theme-custom .manage-root {\n"
                + "    -fx-background-color: " + bg + ";\n"
                + "    -fx-base: " + surface + ";\n"
                + "    -fx-background: " + bg + ";\n"
                + "    -fx-text-fill: #1e293b;\n"
                + "}\n"
                + ".theme-custom .label, .theme-custom .section-label, .theme-custom .action-card-title,\n"
                + ".theme-custom .manage-title, .theme-custom .menu-bar .label {\n"
                + "    -fx-text-fill: #334155;\n"
                + "}\n"
                + ".theme-custom .action-card-desc, .theme-custom .manage-subtitle, .theme-custom .breadcrumb {\n"
                + "    -fx-text-fill: #64748b;\n"
                + "}\n"
                + ".theme-custom .button.btn-primary, .theme-custom .btn-primary {\n"
                + "    -fx-background-color: linear-gradient(to right, " + primary + ", " + accent + ");\n"
                + "    -fx-text-fill: white;\n"
                + "}\n"
                + ".theme-custom .app-header, .theme-custom .manage-toolbar, .theme-custom .action-card,\n"
                + ".theme-custom .dialog-form-root, .theme-custom .app-dialog {\n"
                + "    -fx-background-color: " + surface + ";\n"
                + "}\n"
                + ".theme-custom .text-field, .theme-custom .password-field, .theme-custom .form-control,\n"
                + ".theme-custom .text-area {\n"
                + "    -fx-background-color: derive(" + surface + ", -8%);\n"
                + "    -fx-border-color: derive(" + accent + ", 30%);\n"
                + "}\n"
                + ".theme-custom .table-view, .theme-custom .table-row-cell {\n"
                + "    -fx-background-color: derive(" + surface + ", -6%);\n"
                + "    -fx-control-inner-background: derive(" + surface + ", -6%);\n"
                + "}\n"
                + ".theme-custom .menu-bar {\n"
                + "    -fx-background-color: derive(" + surface + ", -4%);\n"
                + "}\n";
    }

    private boolean isManagedThemeSheet(String sheet) {
        if (sheet == null) {
            return false;
        }
        return sheet.contains("bootstrap-style.css")
                || sheet.contains("theme-dark.css")
                || sheet.contains("theme-light.css")
                || sheet.contains("theme-material.css")
                || sheet.contains("theme-custom.css");
    }

    private String resource(String path) {
        return ThemeManager.class.getResource(path).toExternalForm();
    }

    private ThemeMode parseMode(String mode) {
        try {
            return ThemeMode.valueOf(mode.trim().toUpperCase());
        } catch (Exception e) {
            return ThemeMode.DARK;
        }
    }

    public void resetToDefaults() {
        preferences = new ThemePreferences();
        mergeDefaultsFromAppConfig();
        savePreferences();
        if (preferences.getMode() == ThemeMode.CUSTOM) {
            writeCustomCssFile();
        }
    }

    /** 在暗色/亮色之间快速切换（自定义模式时切到亮色） */
    public ThemeMode toggleDarkLight() {
        if (preferences.getMode() == ThemeMode.LIGHT) {
            preferences.setMode(ThemeMode.DARK);
        } else {
            preferences.setMode(ThemeMode.LIGHT);
        }
        savePreferences();
        return preferences.getMode();
    }

    /** 顶栏按钮文案：显示点击后将切换到的主题 */
    public String getToggleActionLabel() {
        return preferences.getMode() == ThemeMode.LIGHT ? "🌙 暗色" : "☀ 亮色";
    }

    public String getCurrentThemeLabel() {
        switch (preferences.getMode()) {
            case LIGHT:
                return "亮色";
            case CUSTOM:
                return "自定义";
            default:
                return "暗色";
        }
    }
}
