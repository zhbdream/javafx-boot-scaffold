package io.javafxboot.util.selenium;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

/**
 * Selenium 综合工具类
 * 提供常用的 Selenium 操作方法，简化使用
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Component
public class SeleniumUtil {
    
    @Autowired
    @org.springframework.context.annotation.Lazy
    private org.openqa.selenium.WebDriver webDriver;

    private WebDriverWait createWait(int timeoutSeconds) {
        return new WebDriverWait(webDriver, Duration.ofSeconds(timeoutSeconds));
    }
    
    /**
     * 打开URL
     */
    public void openUrl(String url) {
        log.info("打开URL: {}", url);
        webDriver.get(url);
    }
    
    /**
     * 根据ID查找元素
     */
    public WebElement findById(String id) {
        return webDriver.findElement(By.id(id));
    }
    
    /**
     * 根据类名查找元素
     */
    public WebElement findByClassName(String className) {
        return webDriver.findElement(By.className(className));
    }
    
    /**
     * 根据标签名查找元素
     */
    public WebElement findByTagName(String tagName) {
        return webDriver.findElement(By.tagName(tagName));
    }
    
    /**
     * 根据XPath查找元素
     */
    public WebElement findByXPath(String xpath) {
        return webDriver.findElement(By.xpath(xpath));
    }
    
    /**
     * 根据CSS选择器查找元素
     */
    public WebElement findByCssSelector(String cssSelector) {
        return webDriver.findElement(By.cssSelector(cssSelector));
    }
    
    /**
     * 根据链接文本查找元素
     */
    public WebElement findByLinkText(String linkText) {
        return webDriver.findElement(By.linkText(linkText));
    }
    
    /**
     * 根据部分链接文本查找元素
     */
    public WebElement findByPartialLinkText(String partialLinkText) {
        return webDriver.findElement(By.partialLinkText(partialLinkText));
    }
    
    /**
     * 根据名称查找元素
     */
    public WebElement findByName(String name) {
        return webDriver.findElement(By.name(name));
    }
    
    /**
     * 查找所有匹配的元素
     */
    public List<WebElement> findAll(By by) {
        return webDriver.findElements(by);
    }
    
    /**
     * 输入文本（先清空再输入）
     */
    public void inputText(WebElement element, String text) {
        element.clear();
        element.sendKeys(text);
        log.debug("输入文本: {}", text);
    }
    
    /**
     * 输入文本（不清空，追加）
     */
    public void appendText(WebElement element, String text) {
        element.sendKeys(text);
        log.debug("追加文本: {}", text);
    }
    
    /**
     * 点击元素
     */
    public void click(WebElement element) {
        element.click();
        log.debug("点击元素");
    }
    
    /**
     * 点击元素（使用JavaScript，适用于元素被遮挡的情况）
     */
    public void clickByJs(WebElement element) {
        ((org.openqa.selenium.JavascriptExecutor) webDriver).executeScript("arguments[0].click();", element);
        log.debug("使用JavaScript点击元素");
    }
    
    /**
     * 获取元素文本
     */
    public String getText(WebElement element) {
        return element.getText();
    }
    
    /**
     * 获取元素属性值
     */
    public String getAttribute(WebElement element, String attributeName) {
        return element.getAttribute(attributeName);
    }
    
    /**
     * 获取元素是否可见
     */
    public boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 获取元素是否启用
     */
    public boolean isEnabled(WebElement element) {
        try {
            return element.isEnabled();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 获取元素是否选中（用于复选框、单选框）
     */
    public boolean isSelected(WebElement element) {
        try {
            return element.isSelected();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 选择下拉框选项（根据可见文本）
     */
    public void selectByVisibleText(WebElement selectElement, String visibleText) {
        org.openqa.selenium.support.ui.Select select = new org.openqa.selenium.support.ui.Select(selectElement);
        select.selectByVisibleText(visibleText);
        log.debug("选择下拉框选项: {}", visibleText);
    }
    
    /**
     * 选择下拉框选项（根据值）
     */
    public void selectByValue(WebElement selectElement, String value) {
        org.openqa.selenium.support.ui.Select select = new org.openqa.selenium.support.ui.Select(selectElement);
        select.selectByValue(value);
        log.debug("选择下拉框选项值: {}", value);
    }
    
    /**
     * 选择下拉框选项（根据索引）
     */
    public void selectByIndex(WebElement selectElement, int index) {
        org.openqa.selenium.support.ui.Select select = new org.openqa.selenium.support.ui.Select(selectElement);
        select.selectByIndex(index);
        log.debug("选择下拉框选项索引: {}", index);
    }
    
    /**
     * 滚动到元素位置
     */
    public void scrollToElement(WebElement element) {
        ((org.openqa.selenium.JavascriptExecutor) webDriver)
                .executeScript("arguments[0].scrollIntoView(true);", element);
        log.debug("滚动到元素位置");
    }
    
    /**
     * 滚动到页面顶部
     */
    public void scrollToTop() {
        ((org.openqa.selenium.JavascriptExecutor) webDriver)
                .executeScript("window.scrollTo(0, 0);");
        log.debug("滚动到页面顶部");
    }
    
    /**
     * 滚动到页面底部
     */
    public void scrollToBottom() {
        ((org.openqa.selenium.JavascriptExecutor) webDriver)
                .executeScript("window.scrollTo(0, document.body.scrollHeight);");
        log.debug("滚动到页面底部");
    }
    
    /**
     * 等待元素可见
     */
    public WebElement waitForVisible(By by, int timeoutSeconds) {
        WebDriverWait wait = createWait(timeoutSeconds);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }
    
    /**
     * 等待元素可点击
     */
    public WebElement waitForClickable(By by, int timeoutSeconds) {
        WebDriverWait wait = createWait(timeoutSeconds);
        return wait.until(ExpectedConditions.elementToBeClickable(by));
    }
    
    /**
     * 等待元素存在（不一定可见）
     */
    public WebElement waitForPresent(By by, int timeoutSeconds) {
        WebDriverWait wait = createWait(timeoutSeconds);
        return wait.until(ExpectedConditions.presenceOfElementLocated(by));
    }
    
    /**
     * 等待元素消失
     */
    public boolean waitForInvisible(By by, int timeoutSeconds) {
        WebDriverWait wait = createWait(timeoutSeconds);
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(by));
    }
    
    /**
     * 等待页面标题包含指定文本
     */
    public boolean waitForTitleContains(String title, int timeoutSeconds) {
        WebDriverWait wait = createWait(timeoutSeconds);
        return wait.until(ExpectedConditions.titleContains(title));
    }
    
    /**
     * 等待URL包含指定文本
     */
    public boolean waitForUrlContains(String url, int timeoutSeconds) {
        WebDriverWait wait = createWait(timeoutSeconds);
        return wait.until(ExpectedConditions.urlContains(url));
    }
    
    /**
     * 切换到iframe
     */
    public void switchToFrame(WebElement frameElement) {
        webDriver.switchTo().frame(frameElement);
        log.debug("切换到iframe");
    }
    
    /**
     * 切换到iframe（根据索引）
     */
    public void switchToFrame(int index) {
        webDriver.switchTo().frame(index);
        log.debug("切换到iframe，索引: {}", index);
    }
    
    /**
     * 切换到iframe（根据名称或ID）
     */
    public void switchToFrame(String nameOrId) {
        webDriver.switchTo().frame(nameOrId);
        log.debug("切换到iframe，名称或ID: {}", nameOrId);
    }
    
    /**
     * 切换回主窗口
     */
    public void switchToDefaultContent() {
        webDriver.switchTo().defaultContent();
        log.debug("切换回主窗口");
    }
    
    /**
     * 切换到父窗口
     */
    public void switchToParentFrame() {
        webDriver.switchTo().parentFrame();
        log.debug("切换到父窗口");
    }
    
    /**
     * 切换到指定窗口（根据窗口句柄）
     */
    public void switchToWindow(String windowHandle) {
        webDriver.switchTo().window(windowHandle);
        log.debug("切换到窗口: {}", windowHandle);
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
    public java.util.Set<String> getAllWindowHandles() {
        return webDriver.getWindowHandles();
    }
    
    /**
     * 切换到新打开的窗口
     */
    public void switchToNewWindow() {
        String currentHandle = webDriver.getWindowHandle();
        for (String handle : webDriver.getWindowHandles()) {
            if (!handle.equals(currentHandle)) {
                webDriver.switchTo().window(handle);
                log.debug("切换到新窗口: {}", handle);
                break;
            }
        }
    }
    
    /**
     * 关闭当前窗口
     */
    public void closeWindow() {
        webDriver.close();
        log.debug("关闭当前窗口");
    }
    
    /**
     * 刷新页面
     */
    public void refresh() {
        webDriver.navigate().refresh();
        log.debug("刷新页面");
    }
    
    /**
     * 返回上一页
     */
    public void back() {
        webDriver.navigate().back();
        log.debug("返回上一页");
    }
    
    /**
     * 前进下一页
     */
    public void forward() {
        webDriver.navigate().forward();
        log.debug("前进下一页");
    }
    
    /**
     * 获取页面标题
     */
    public String getTitle() {
        return webDriver.getTitle();
    }
    
    /**
     * 获取当前URL
     */
    public String getCurrentUrl() {
        return webDriver.getCurrentUrl();
    }
    
    /**
     * 获取页面源码
     */
    public String getPageSource() {
        return webDriver.getPageSource();
    }
    
    /**
     * 执行JavaScript
     */
    public Object executeJs(String script, Object... args) {
        return ((org.openqa.selenium.JavascriptExecutor) webDriver).executeScript(script, args);
    }
    
    /**
     * 设置隐式等待时间
     */
    public void setImplicitWait(int seconds) {
        webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(seconds));
        log.debug("设置隐式等待时间: {}秒", seconds);
    }
    
    /**
     * 获取WebDriver实例（用于高级操作）
     */
    public WebDriver getWebDriver() {
        return webDriver;
    }
}

