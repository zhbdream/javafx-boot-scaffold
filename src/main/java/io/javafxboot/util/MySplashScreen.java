package io.javafxboot.util;

import de.felixroske.jfxsupport.SplashScreen;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.springframework.stereotype.Component;

/**
 * 自定义启动首屏
 * 
 * @author ceadeal
 * @date 2024
 */
@Component
public class MySplashScreen extends SplashScreen {

    public MySplashScreen() {
        super();
    }

    @Override
    public Parent getParent() {
        // 创建自定义启动画面
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setBackground(new Background(new BackgroundFill(Color.WHITE, null, null)));
        root.setPadding(new Insets(40));
        
        // 应用名称
        Label titleLabel = new Label("系统管理平台");
        titleLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 36));
        titleLabel.setTextFill(Color.web("#2c3e50"));
        
        // 版本信息
        Label versionLabel = new Label("Version 1.0");
        versionLabel.setFont(Font.font("Microsoft YaHei", 14));
        versionLabel.setTextFill(Color.web("#7f8c8d"));
        
        // 加载指示器
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setPrefSize(50, 50);
        
        // 加载提示
        Label loadingLabel = new Label("正在启动...");
        loadingLabel.setFont(Font.font("Microsoft YaHei", 14));
        loadingLabel.setTextFill(Color.web("#34495e"));
        
        root.getChildren().addAll(titleLabel, versionLabel, progressIndicator, loadingLabel);
        
        return root;
    }

    @Override
    public boolean visible() {
        return true;
    }

    @Override
    public String getImagePath() {
        // 返回 null，使用自定义的 getParent() 方法创建的界面
        return null;
    }
}
