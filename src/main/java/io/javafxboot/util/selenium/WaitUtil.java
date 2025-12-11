package io.javafxboot.util.selenium;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * 等待工具类
 * 提供各种等待方法，处理页面加载和元素出现
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Component
public class WaitUtil {
    
    @Autowired
    @org.springframework.context.annotation.Lazy
    private WebDriver webDriver;
    
    /**
     * 默认超时时间（秒）
     */
    private static final int DEFAULT_TIMEOUT = 10;
    
    /**
     * 等待元素可见（使用默认超时时间）
     */
    public WebElement waitForVisible(By by) {
        return waitForVisible(by, DEFAULT_TIMEOUT);
    }
    
    /**
     * 等待元素可见
     */
    public WebElement waitForVisible(By by, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("等待元素可见: {}, 超时时间: {}秒", by, timeoutSeconds);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }
    
    /**
     * 等待元素可点击（使用默认超时时间）
     */
    public WebElement waitForClickable(By by) {
        return waitForClickable(by, DEFAULT_TIMEOUT);
    }
    
    /**
     * 等待元素可点击
     */
    public WebElement waitForClickable(By by, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("等待元素可点击: {}, 超时时间: {}秒", by, timeoutSeconds);
        return wait.until(ExpectedConditions.elementToBeClickable(by));
    }
    
    /**
     * 等待元素存在（不一定可见）
     */
    public WebElement waitForPresent(By by) {
        return waitForPresent(by, DEFAULT_TIMEOUT);
    }
    
    /**
     * 等待元素存在（不一定可见）
     */
    public WebElement waitForPresent(By by, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("等待元素存在: {}, 超时时间: {}秒", by, timeoutSeconds);
        return wait.until(ExpectedConditions.presenceOfElementLocated(by));
    }
    
    /**
     * 等待元素消失
     */
    public boolean waitForInvisible(By by) {
        return waitForInvisible(by, DEFAULT_TIMEOUT);
    }
    
    /**
     * 等待元素消失
     */
    public boolean waitForInvisible(By by, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("等待元素消失: {}, 超时时间: {}秒", by, timeoutSeconds);
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(by));
    }
    
    /**
     * 等待元素包含指定文本
     */
    public boolean waitForTextToBePresent(By by, String text) {
        return waitForTextToBePresent(by, text, DEFAULT_TIMEOUT);
    }
    
    /**
     * 等待元素包含指定文本
     */
    public boolean waitForTextToBePresent(By by, String text, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("等待元素包含文本: {}, 文本: {}, 超时时间: {}秒", by, text, timeoutSeconds);
        return wait.until(ExpectedConditions.textToBePresentInElementLocated(by, text));
    }
    
    /**
     * 等待页面标题包含指定文本
     */
    public boolean waitForTitleContains(String title) {
        return waitForTitleContains(title, DEFAULT_TIMEOUT);
    }
    
    /**
     * 等待页面标题包含指定文本
     */
    public boolean waitForTitleContains(String title, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("等待页面标题包含: {}, 超时时间: {}秒", title, timeoutSeconds);
        return wait.until(ExpectedConditions.titleContains(title));
    }
    
    /**
     * 等待页面标题等于指定文本
     */
    public boolean waitForTitleIs(String title) {
        return waitForTitleIs(title, DEFAULT_TIMEOUT);
    }
    
    /**
     * 等待页面标题等于指定文本
     */
    public boolean waitForTitleIs(String title, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("等待页面标题等于: {}, 超时时间: {}秒", title, timeoutSeconds);
        return wait.until(ExpectedConditions.titleIs(title));
    }
    
    /**
     * 等待URL包含指定文本
     */
    public boolean waitForUrlContains(String url) {
        return waitForUrlContains(url, DEFAULT_TIMEOUT);
    }
    
    /**
     * 等待URL包含指定文本
     */
    public boolean waitForUrlContains(String url, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("等待URL包含: {}, 超时时间: {}秒", url, timeoutSeconds);
        return wait.until(ExpectedConditions.urlContains(url));
    }
    
    /**
     * 等待URL等于指定文本
     */
    public boolean waitForUrlToBe(String url) {
        return waitForUrlToBe(url, DEFAULT_TIMEOUT);
    }
    
    /**
     * 等待URL等于指定文本
     */
    public boolean waitForUrlToBe(String url, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("等待URL等于: {}, 超时时间: {}秒", url, timeoutSeconds);
        return wait.until(ExpectedConditions.urlToBe(url));
    }
    
    /**
     * 等待元素数量大于指定值
     */
    public boolean waitForNumberOfElementsToBeMoreThan(By by, int number) {
        return waitForNumberOfElementsToBeMoreThan(by, number, DEFAULT_TIMEOUT);
    }
    
    /**
     * 等待元素数量大于指定值
     */
    public boolean waitForNumberOfElementsToBeMoreThan(By by, int number, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("等待元素数量大于: {}, 数量: {}, 超时时间: {}秒", by, number, timeoutSeconds);
        try {
            wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(by, number));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 等待元素数量等于指定值
     */
    public boolean waitForNumberOfElementsToBe(By by, int number) {
        return waitForNumberOfElementsToBe(by, number, DEFAULT_TIMEOUT);
    }
    
    /**
     * 等待元素数量等于指定值
     */
    public boolean waitForNumberOfElementsToBe(By by, int number, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("等待元素数量等于: {}, 数量: {}, 超时时间: {}秒", by, number, timeoutSeconds);
        try {
            wait.until(ExpectedConditions.numberOfElementsToBe(by, number));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 等待元素被选中（用于复选框、单选框）
     */
    public boolean waitForElementToBeSelected(By by) {
        return waitForElementToBeSelected(by, DEFAULT_TIMEOUT);
    }
    
    /**
     * 等待元素被选中（用于复选框、单选框）
     */
    public boolean waitForElementToBeSelected(By by, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("等待元素被选中: {}, 超时时间: {}秒", by, timeoutSeconds);
        return wait.until(ExpectedConditions.elementToBeSelected(by));
    }
    
    /**
     * 等待元素属性包含指定值
     */
    public boolean waitForAttributeContains(WebElement element, String attribute, String value) {
        return waitForAttributeContains(element, attribute, value, DEFAULT_TIMEOUT);
    }
    
    /**
     * 等待元素属性包含指定值
     */
    public boolean waitForAttributeContains(WebElement element, String attribute, String value, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("等待元素属性包含: {}, 属性: {}, 值: {}, 超时时间: {}秒", 
                element, attribute, value, timeoutSeconds);
        return wait.until(ExpectedConditions.attributeContains(element, attribute, value));
    }
    
    /**
     * 自定义等待条件
     */
    public <T> T waitFor(Function<WebDriver, T> condition, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, timeoutSeconds);
        log.debug("自定义等待条件, 超时时间: {}秒", timeoutSeconds);
        return wait.until(condition);
    }
    
    /**
     * 固定等待（不推荐，尽量使用显式等待）
     */
    public void sleep(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
            log.debug("固定等待: {}秒", seconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("等待被中断", e);
        }
    }
    
    /**
     * 固定等待（毫秒）
     */
    public void sleepMillis(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
            log.debug("固定等待: {}毫秒", milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("等待被中断", e);
        }
    }
    
    /**
     * 设置隐式等待时间
     */
    public void setImplicitWait(int seconds) {
        webDriver.manage().timeouts().implicitlyWait(seconds, TimeUnit.SECONDS);
        log.debug("设置隐式等待时间: {}秒", seconds);
    }
    
    /**
     * 设置页面加载超时时间
     */
    public void setPageLoadTimeout(int seconds) {
        webDriver.manage().timeouts().pageLoadTimeout(seconds, TimeUnit.SECONDS);
        log.debug("设置页面加载超时时间: {}秒", seconds);
    }
    
    /**
     * 设置脚本执行超时时间
     */
    public void setScriptTimeout(int seconds) {
        webDriver.manage().timeouts().setScriptTimeout(seconds, TimeUnit.SECONDS);
        log.debug("设置脚本执行超时时间: {}秒", seconds);
    }
}

