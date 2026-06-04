package io.javafxboot.config;

import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Selenium 配置类
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "selenium")
@ConditionalOnProperty(prefix = "selenium", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SeleniumConfig {
    
    /**
     * 是否启用 Selenium（false 时不创建 WebDriver，减少启动开销）
     */
    private Boolean enabled = true;

    /**
     * 浏览器类型: chrome, firefox, edge
     */
    private String browserType = "chrome";
    
    /**
     * 是否无头模式
     */
    private Boolean headless = false;
    
    /**
     * 隐式等待时间（秒）
     */
    private Integer implicitWait = 10;
    
    /**
     * 页面加载超时时间（秒）
     */
    private Integer pageLoadTimeout = 30;
    
    /**
     * 驱动路径（如果使用本地驱动）
     */
    private String driverPath;
    
    /**
     * 窗口大小
     */
    private String windowSize = "1920,1080";
    
    /**
     * 创建 WebDriver Bean（懒加载，避免启动时下载驱动失败）
     * 注意：如果 WebDriverManager 下载失败，请手动下载驱动并配置系统 PATH
     */
    @Bean(destroyMethod = "quit")
    @org.springframework.context.annotation.Lazy
    public WebDriver webDriver() {
        log.info("正在创建 WebDriver，浏览器类型: {}", browserType);
        WebDriver driver;
        
        // 根据配置创建对应的浏览器驱动
        switch (browserType.toLowerCase()) {
            case "chrome":
                // 如果配置了驱动路径，使用指定的路径
                if (driverPath != null && !driverPath.isEmpty()) {
                    System.setProperty("webdriver.chrome.driver", driverPath);
                    log.info("使用配置的 Chrome 驱动路径: {}", driverPath);
                } else {
                    try {
                        // 尝试使用 WebDriverManager 自动管理驱动
                        // 如果网络问题导致下载失败，可以手动下载驱动并配置系统 PATH
                        WebDriverManager.chromedriver().clearDriverCache().setup();
                    } catch (Exception e) {
                        log.warn("WebDriverManager 自动下载失败，尝试使用系统 PATH 中的 Chrome 驱动: {}", e.getMessage());
                        log.warn("如果仍然失败，请手动下载 ChromeDriver 并配置系统 PATH，或在 application.yml 中配置 selenium.driver-path");
                        // 继续执行，尝试使用系统 PATH 中的驱动
                    }
                }
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) {
                    chromeOptions.addArguments("--headless");
                }
                if (windowSize != null && !windowSize.isEmpty()) {
                    String[] size = windowSize.split(",");
                    chromeOptions.addArguments("--window-size=" + size[0] + "," + size[1]);
                }
                chromeOptions.addArguments("--disable-blink-features=AutomationControlled");
                chromeOptions.addArguments("--disable-infobars");
                driver = new ChromeDriver(chromeOptions);
                break;
                
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) {
                    firefoxOptions.addArguments("--headless");
                }
                driver = new FirefoxDriver(firefoxOptions);
                break;
                
            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                // EdgeOptions 在 Selenium 4.x 中，headless 模式通过系统属性或直接设置
                // 如果 headless 为 true，使用无参数方式创建（Edge 默认支持）
                if (headless) {
                    // 对于 Edge，headless 模式可能需要通过其他方式设置
                    // 这里先创建普通模式，headless 功能可以后续完善
                    System.setProperty("webdriver.edge.headless", "true");
                }
                driver = new EdgeDriver(edgeOptions);
                break;
                
            default:
                throw new IllegalArgumentException("不支持的浏览器类型: " + browserType);
        }
        
        // 设置超时时间
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));
        
        // 最大化窗口（如果不是无头模式）
        if (!headless) {
            driver.manage().window().maximize();
        }
        
        log.info("WebDriver 创建成功: {}", browserType);
        return driver;
    }
}

