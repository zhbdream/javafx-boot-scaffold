package io.javafxboot.config.theme;

import lombok.Data;

@Data
public class ThemePreferences {
    private ThemeMode mode = ThemeMode.DARK;
    private boolean materialStyle = true;
    private String primaryColor = "#0891b2";
    private String accentColor = "#6366f1";
    private String backgroundColor = "#0b1120";
    private String surfaceColor = "#151d2e";
    /** 0 表示跟随系统自动 HiDPI */
    private double uiScale = 0;
}
