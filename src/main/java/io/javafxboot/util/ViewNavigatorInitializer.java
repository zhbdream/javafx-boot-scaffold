package io.javafxboot.util;

import io.javafxboot.config.theme.ThemeManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 将 Spring Bean 注入到静态 ViewNavigator
 */
@Component
public class ViewNavigatorInitializer {

    @Autowired
    public ViewNavigatorInitializer(MainViewRefresher mainViewRefresher, ThemeManager themeManager) {
        ViewNavigator.setMainViewRefresher(mainViewRefresher);
        ViewNavigator.setThemeManager(themeManager);
    }
}
