package io.javafxboot.util.selenium;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * 窗口管理工具类
 * 提供窗口的切换、大小调整等功能
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Component
public class WindowUtil {
    
    @Autowired
    @org.springframework.context.annotation.Lazy
    private WebDriver webDriver;
    
    /**
     * 最大化窗口
     */
    public void maximize() {
        webDriver.manage().window().maximize();
        log.debug("最大化窗口");
    }
    
    /**
     * 最小化窗口（注意：Selenium 4.x 可能不支持，使用 setPosition 替代）
     */
    public void minimize() {
        try {
            // 尝试最小化（某些浏览器可能不支持）
            webDriver.manage().window().setPosition(new Point(-2000, -2000));
            log.debug("最小化窗口（移动到屏幕外）");
        } catch (Exception e) {
            log.warn("最小化窗口失败，某些浏览器可能不支持", e);
        }
    }
    
    /**
     * 全屏窗口
     */
    public void fullscreen() {
        webDriver.manage().window().fullscreen();
        log.debug("全屏窗口");
    }
    
    /**
     * 设置窗口大小
     */
    public void setSize(int width, int height) {
        webDriver.manage().window().setSize(new Dimension(width, height));
        log.debug("设置窗口大小: {}x{}", width, height);
    }
    
    /**
     * 获取窗口大小
     */
    public Dimension getSize() {
        return webDriver.manage().window().getSize();
    }
    
    /**
     * 设置窗口位置
     */
    public void setPosition(int x, int y) {
        webDriver.manage().window().setPosition(new Point(x, y));
        log.debug("设置窗口位置: ({}, {})", x, y);
    }
    
    /**
     * 获取窗口位置
     */
    public Point getPosition() {
        return webDriver.manage().window().getPosition();
    }
    
    /**
     * 获取当前窗口句柄
     */
    public String getCurrentWindowHandle() {
        return webDriver.getWindowHandle();
    }
    
    /**
     * 获取所有窗口句柄
     */
    public Set<String> getAllWindowHandles() {
        return webDriver.getWindowHandles();
    }
    
    /**
     * 切换到指定窗口
     */
    public void switchToWindow(String windowHandle) {
        webDriver.switchTo().window(windowHandle);
        log.debug("切换到窗口: {}", windowHandle);
    }
    
    /**
     * 切换到新打开的窗口
     */
    public void switchToNewWindow() {
        String currentHandle = webDriver.getWindowHandle();
        Set<String> handles = webDriver.getWindowHandles();
        for (String handle : handles) {
            if (!handle.equals(currentHandle)) {
                webDriver.switchTo().window(handle);
                log.debug("切换到新窗口: {}", handle);
                break;
            }
        }
    }
    
    /**
     * 切换到第一个窗口
     */
    public void switchToFirstWindow() {
        Set<String> handles = webDriver.getWindowHandles();
        if (!handles.isEmpty()) {
            String firstHandle = handles.iterator().next();
            webDriver.switchTo().window(firstHandle);
            log.debug("切换到第一个窗口: {}", firstHandle);
        }
    }
    
    /**
     * 切换到最后一个窗口
     */
    public void switchToLastWindow() {
        Set<String> handles = webDriver.getWindowHandles();
        String lastHandle = null;
        for (String handle : handles) {
            lastHandle = handle;
        }
        if (lastHandle != null) {
            webDriver.switchTo().window(lastHandle);
            log.debug("切换到最后一个窗口: {}", lastHandle);
        }
    }
    
    /**
     * 关闭当前窗口
     */
    public void close() {
        webDriver.close();
        log.debug("关闭当前窗口");
    }
    
    /**
     * 关闭所有窗口（除了当前窗口）
     */
    public void closeOtherWindows() {
        String currentHandle = webDriver.getWindowHandle();
        Set<String> handles = webDriver.getWindowHandles();
        for (String handle : handles) {
            if (!handle.equals(currentHandle)) {
                webDriver.switchTo().window(handle);
                webDriver.close();
                log.debug("关闭窗口: {}", handle);
            }
        }
        // 切换回原窗口
        webDriver.switchTo().window(currentHandle);
    }
    
    /**
     * 获取窗口数量
     */
    public int getWindowCount() {
        return webDriver.getWindowHandles().size();
    }
}

