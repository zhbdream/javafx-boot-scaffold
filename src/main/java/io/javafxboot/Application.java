package io.javafxboot;

import io.javafxboot.config.AppConfig;
import io.javafxboot.config.UserContext;
import io.javafxboot.config.theme.ThemeManager;
import io.javafxboot.util.ConfigReader;
import io.javafxboot.util.MySplashScreen;
import io.javafxboot.view.LoginView;
import io.javafxboot.view.MainView;
import de.felixroske.jfxsupport.AbstractFxmlView;
import de.felixroske.jfxsupport.AbstractJavaFxApplicationSupport;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Collection;
import java.util.Collections;

@Slf4j
@SpringBootApplication
@ConfigurationPropertiesScan("io.javafxboot.config")
public class Application extends AbstractJavaFxApplicationSupport implements ApplicationRunner {
    
    public static void main(String[] args) {
        ThemeManager.initHiDpiBeforeLaunch();
        // SpringApplication.run(Application.class, args);
        // 根据配置文件决定启动登录界面还是主界面
        boolean enableAuth = ConfigReader.isAuthEnabled();
        Class<? extends AbstractFxmlView> initialViewClass = enableAuth ? LoginView.class : MainView.class;
        
        if (enableAuth) {
            System.out.println("登录验证已启用，启动登录界面");
        } else {
            System.out.println("登录验证已禁用，直接启动主界面");
        }
        
        launch(Application.class, initialViewClass, new MySplashScreen(), args);
    }

    /**
     * Spring 容器启动时执行一些初始化操作，如：加载自定义资源...
     * 此方法自行完之后，JavaFx应用程序启动画面才会关闭，原因分析：
     * 1 de.felixroske.jfxsupport.AbstractJavaFxApplicationSupport[row:120].init() 重写了 javafx.application.Application.init()
     * 2 先启动SpringBoot应用，当SpringBoot应用启动完毕时，执行了两个异步操作，第二个异步操作是关闭启动画面
     * @param args
     * @throws Exception
     */
    @Override
    public void run(ApplicationArguments args) {
        log.info("Application 初始化完成");
    }

    @Override
    public void init() throws Exception {
        log.info("init");
        super.init();
    }

    @Override
    public void start(Stage stage) throws Exception {
        log.info("start");
        super.start(stage);
    }

    @Override
    public void beforeShowingSplash(Stage splashStage) {
        super.beforeShowingSplash(splashStage);
        log.info("beforeShowingSplash");
    }

    @Override
    public void beforeInitialView(Stage stage, ConfigurableApplicationContext ctx) {
        log.info("beforeInitialView");
        super.beforeInitialView(stage, ctx);
        
        // 读取应用配置并记录
        AppConfig appConfig = ctx.getBean(AppConfig.class);
        boolean enableAuth = appConfig.getEnableAuth() != null && appConfig.getEnableAuth();
        log.info("登录验证配置: enable-auth = {}", enableAuth);
        
        // 如果未启用登录验证，设置一个默认用户（用于界面显示）
        if (!enableAuth) {
            log.info("登录验证已禁用，使用游客模式");
            // 创建一个虚拟用户信息（仅用于显示）
            io.javafxboot.entity.User guestUser = new io.javafxboot.entity.User();
            guestUser.setUsername("guest");
            guestUser.setNickname("游客");
            ctx.getBean(UserContext.class).setGuestUser(guestUser);
        }
        
        // 应用主题系统
        ThemeManager themeManager = ctx.getBean(ThemeManager.class);
        if (stage.getScene() != null) {
            themeManager.applyToScene(stage.getScene());
            log.info("主题系统已加载: mode={}", themeManager.getPreferences().getMode());
        }
        // 在非JavaFX应用程序主线程上运行指定的Runnable
//        Platform.runLater(() -> {
//            Alert alert = new Alert(Alert.AlertType.INFORMATION);
//            alert.setContentText("Spring application context Initialized.");
//            alert.show();
//        });
    }

    @Override
    public void stop() throws Exception {
        log.info("stop");
        super.stop();
    }

    // 虽然在application.yml中可以设置应用图标，但是首屏启动时的应用图标未改变，建议在此处覆盖默认图标
    @Override
    public Collection<Image> loadDefaultIcons() {
        return Collections.singletonList(new Image(getClass().getResource("/icon/icon.png").toExternalForm()));
    }

}
