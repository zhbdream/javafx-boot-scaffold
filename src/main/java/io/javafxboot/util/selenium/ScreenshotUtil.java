package io.javafxboot.util.selenium;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 截图工具类
 * 提供页面和元素的截图功能
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Component
public class ScreenshotUtil {
    
    @Autowired
    @org.springframework.context.annotation.Lazy
    private WebDriver webDriver;
    
    /**
     * 默认截图保存目录
     */
    private static final String DEFAULT_SCREENSHOT_DIR = "screenshots";
    
    /**
     * 截图并保存到文件（使用默认路径）
     */
    public String takeScreenshot() {
        return takeScreenshot(DEFAULT_SCREENSHOT_DIR);
    }
    
    /**
     * 截图并保存到指定目录
     */
    public String takeScreenshot(String saveDir) {
        String fileName = generateFileName();
        return takeScreenshot(saveDir, fileName);
    }
    
    /**
     * 截图并保存到指定路径
     */
    public String takeScreenshot(String saveDir, String fileName) {
        try {
            // 确保目录存在
            Path dirPath = Paths.get(saveDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
            
            // 截图
            TakesScreenshot screenshot = (TakesScreenshot) webDriver;
            File screenshotFile = screenshot.getScreenshotAs(OutputType.FILE);
            
            // 保存到指定路径
            Path targetPath = Paths.get(saveDir, fileName);
            Files.copy(screenshotFile.toPath(), targetPath);
            
            log.info("截图保存成功: {}", targetPath.toAbsolutePath());
            return targetPath.toAbsolutePath().toString();
        } catch (IOException e) {
            log.error("截图保存失败", e);
            throw new RuntimeException("截图保存失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 截图并返回Base64字符串
     */
    public String takeScreenshotAsBase64() {
        TakesScreenshot screenshot = (TakesScreenshot) webDriver;
        return screenshot.getScreenshotAs(OutputType.BASE64);
    }
    
    /**
     * 截图并返回字节数组
     */
    public byte[] takeScreenshotAsBytes() {
        TakesScreenshot screenshot = (TakesScreenshot) webDriver;
        return screenshot.getScreenshotAs(OutputType.BYTES);
    }
    
    /**
     * 对指定元素截图
     */
    public String takeElementScreenshot(WebElement element, String saveDir) {
        String fileName = generateFileName();
        return takeElementScreenshot(element, saveDir, fileName);
    }
    
    /**
     * 对指定元素截图
     */
    public String takeElementScreenshot(WebElement element, String saveDir, String fileName) {
        try {
            // 确保目录存在
            Path dirPath = Paths.get(saveDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
            
            // 元素截图
            File screenshotFile = element.getScreenshotAs(OutputType.FILE);
            
            // 保存到指定路径
            Path targetPath = Paths.get(saveDir, fileName);
            Files.copy(screenshotFile.toPath(), targetPath);
            
            log.info("元素截图保存成功: {}", targetPath.toAbsolutePath());
            return targetPath.toAbsolutePath().toString();
        } catch (IOException e) {
            log.error("元素截图保存失败", e);
            throw new RuntimeException("元素截图保存失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 对指定元素截图并返回Base64字符串
     */
    public String takeElementScreenshotAsBase64(WebElement element) {
        return element.getScreenshotAs(OutputType.BASE64);
    }
    
    /**
     * 对指定元素截图并返回字节数组
     */
    public byte[] takeElementScreenshotAsBytes(WebElement element) {
        return element.getScreenshotAs(OutputType.BYTES);
    }
    
    /**
     * 生成文件名（带时间戳）
     */
    private String generateFileName() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");
        String timestamp = LocalDateTime.now().format(formatter);
        return "screenshot_" + timestamp + ".png";
    }
}

