package io.javafxboot.util;

import de.felixroske.jfxsupport.AbstractFxmlView;
import de.felixroske.jfxsupport.AbstractJavaFxApplicationSupport;
import io.javafxboot.config.theme.ThemeManager;
import io.javafxboot.view.MainView;
import javafx.application.Platform;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class ViewNavigator {

    private static MainViewRefresher mainViewRefresher;
    private static ThemeManager themeManager;

    private ViewNavigator() {
    }

    static void setMainViewRefresher(MainViewRefresher refresher) {
        mainViewRefresher = refresher;
    }

    static void setThemeManager(ThemeManager manager) {
        themeManager = manager;
    }

    public static void show(Class<? extends AbstractFxmlView> viewClass) {
        try {
            AbstractJavaFxApplicationSupport.showView(viewClass);
            applyThemeToPrimaryStage();
            if (MainView.class.equals(viewClass) && mainViewRefresher != null) {
                mainViewRefresher.refresh();
            }
        } catch (Exception e) {
            log.error("切换视图失败: {}", viewClass.getSimpleName(), e);
            DialogHelper.showWarning(null, "错误", "切换界面失败: " + e.getMessage());
        }
    }

    private static void applyThemeToPrimaryStage() {
        if (themeManager == null) {
            return;
        }
        Platform.runLater(() -> {
            Stage stage = AbstractJavaFxApplicationSupport.getStage();
            if (stage != null && stage.getScene() != null) {
                themeManager.applyToScene(stage.getScene());
            }
        });
    }
}
