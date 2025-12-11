package io.javafxboot.util.selenium;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * JavaScript 执行工具类
 * 提供 JavaScript 执行和常用操作
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Component
public class JavaScriptUtil {
    
    @Autowired
    @org.springframework.context.annotation.Lazy
    private WebDriver webDriver;
    
    /**
     * 获取 JavascriptExecutor
     */
    private JavascriptExecutor getJsExecutor() {
        return (JavascriptExecutor) webDriver;
    }
    
    /**
     * 执行JavaScript
     */
    public Object executeScript(String script, Object... args) {
        log.debug("执行JavaScript: {}", script);
        return getJsExecutor().executeScript(script, args);
    }
    
    /**
     * 执行异步JavaScript
     */
    public Object executeAsyncScript(String script, Object... args) {
        log.debug("执行异步JavaScript: {}", script);
        return getJsExecutor().executeAsyncScript(script, args);
    }
    
    /**
     * 滚动到页面顶部
     */
    public void scrollToTop() {
        executeScript("window.scrollTo(0, 0);");
        log.debug("滚动到页面顶部");
    }
    
    /**
     * 滚动到页面底部
     */
    public void scrollToBottom() {
        executeScript("window.scrollTo(0, document.body.scrollHeight);");
        log.debug("滚动到页面底部");
    }
    
    /**
     * 滚动指定距离
     */
    public void scrollBy(int x, int y) {
        executeScript("window.scrollBy(arguments[0], arguments[1]);", x, y);
        log.debug("滚动距离: x={}, y={}", x, y);
    }
    
    /**
     * 滚动到指定位置
     */
    public void scrollTo(int x, int y) {
        executeScript("window.scrollTo(arguments[0], arguments[1]);", x, y);
        log.debug("滚动到位置: x={}, y={}", x, y);
    }
    
    /**
     * 滚动到元素位置
     */
    public void scrollToElement(WebElement element) {
        executeScript("arguments[0].scrollIntoView(true);", element);
        log.debug("滚动到元素位置");
    }
    
    /**
     * 滚动到元素位置（平滑滚动）
     */
    public void scrollToElementSmooth(WebElement element) {
        executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
        log.debug("平滑滚动到元素位置");
    }
    
    /**
     * 点击元素（使用JavaScript）
     */
    public void clickElement(WebElement element) {
        executeScript("arguments[0].click();", element);
        log.debug("使用JavaScript点击元素");
    }
    
    /**
     * 设置元素值（使用JavaScript）
     */
    public void setElementValue(WebElement element, String value) {
        executeScript("arguments[0].value = arguments[1];", element, value);
        log.debug("使用JavaScript设置元素值: {}", value);
    }
    
    /**
     * 获取元素值（使用JavaScript）
     */
    public String getElementValue(WebElement element) {
        Object value = executeScript("return arguments[0].value;", element);
        return value != null ? value.toString() : null;
    }
    
    /**
     * 高亮元素（用于调试）
     */
    public void highlightElement(WebElement element) {
        String originalStyle = (String) executeScript("return arguments[0].getAttribute('style');", element);
        executeScript("arguments[0].setAttribute('style', arguments[1]);", 
                element, "border: 3px solid red; background: yellow;");
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        executeScript("arguments[0].setAttribute('style', arguments[1]);", element, originalStyle);
        log.debug("高亮元素");
    }
    
    /**
     * 移除元素
     */
    public void removeElement(WebElement element) {
        executeScript("arguments[0].remove();", element);
        log.debug("移除元素");
    }
    
    /**
     * 显示元素
     */
    public void showElement(WebElement element) {
        executeScript("arguments[0].style.display = 'block';", element);
        log.debug("显示元素");
    }
    
    /**
     * 隐藏元素
     */
    public void hideElement(WebElement element) {
        executeScript("arguments[0].style.display = 'none';", element);
        log.debug("隐藏元素");
    }
    
    /**
     * 获取页面标题
     */
    public String getPageTitle() {
        return (String) executeScript("return document.title;");
    }
    
    /**
     * 获取页面URL
     */
    public String getPageUrl() {
        return (String) executeScript("return window.location.href;");
    }
    
    /**
     * 刷新页面
     */
    public void refresh() {
        executeScript("location.reload();");
        log.debug("刷新页面");
    }
    
    /**
     * 返回上一页
     */
    public void goBack() {
        executeScript("history.back();");
        log.debug("返回上一页");
    }
    
    /**
     * 前进下一页
     */
    public void goForward() {
        executeScript("history.forward();");
        log.debug("前进下一页");
    }
    
    /**
     * 打开新窗口
     */
    public void openNewWindow(String url) {
        executeScript("window.open(arguments[0]);", url);
        log.debug("打开新窗口: {}", url);
    }
    
    /**
     * 关闭当前窗口
     */
    public void closeWindow() {
        executeScript("window.close();");
        log.debug("关闭当前窗口");
    }
    
    /**
     * 获取页面加载状态
     */
    public String getPageReadyState() {
        return (String) executeScript("return document.readyState;");
    }
    
    /**
     * 等待页面加载完成
     */
    public void waitForPageLoad() {
        executeScript("return document.readyState").equals("complete");
        log.debug("等待页面加载完成");
    }
    
    /**
     * 获取窗口大小
     */
    public Object getWindowSize() {
        return executeScript("return {width: window.innerWidth, height: window.innerHeight};");
    }
    
    /**
     * 设置窗口大小
     */
    public void setWindowSize(int width, int height) {
        executeScript("window.resizeTo(arguments[0], arguments[1]);", width, height);
        log.debug("设置窗口大小: {}x{}", width, height);
    }
    
    /**
     * 获取元素位置和大小
     */
    public Object getElementBounds(WebElement element) {
        return executeScript(
                "var rect = arguments[0].getBoundingClientRect();" +
                "return {x: rect.left, y: rect.top, width: rect.width, height: rect.height};",
                element);
    }
}

