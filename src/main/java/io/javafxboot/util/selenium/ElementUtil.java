package io.javafxboot.util.selenium;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 元素操作工具类
 * 提供丰富的元素操作方法
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Component
public class ElementUtil {
    
    @Autowired
    @org.springframework.context.annotation.Lazy
    private WebDriver webDriver;
    
    /**
     * 输入文本（先清空）
     */
    public void inputText(WebElement element, String text) {
        element.clear();
        element.sendKeys(text);
        log.debug("输入文本: {}", text);
    }
    
    /**
     * 追加文本（不清空）
     */
    public void appendText(WebElement element, String text) {
        element.sendKeys(text);
        log.debug("追加文本: {}", text);
    }
    
    /**
     * 清空输入框
     */
    public void clear(WebElement element) {
        element.clear();
        log.debug("清空输入框");
    }
    
    /**
     * 点击元素
     */
    public void click(WebElement element) {
        element.click();
        log.debug("点击元素");
    }
    
    /**
     * 使用JavaScript点击元素（适用于元素被遮挡的情况）
     */
    public void clickByJs(WebElement element) {
        ((org.openqa.selenium.JavascriptExecutor) webDriver).executeScript("arguments[0].click();", element);
        log.debug("使用JavaScript点击元素");
    }
    
    /**
     * 双击元素
     */
    public void doubleClick(WebElement element) {
        Actions actions = new Actions(webDriver);
        actions.doubleClick(element).perform();
        log.debug("双击元素");
    }
    
    /**
     * 右键点击元素
     */
    public void rightClick(WebElement element) {
        Actions actions = new Actions(webDriver);
        actions.contextClick(element).perform();
        log.debug("右键点击元素");
    }
    
    /**
     * 鼠标悬停
     */
    public void hover(WebElement element) {
        Actions actions = new Actions(webDriver);
        actions.moveToElement(element).perform();
        log.debug("鼠标悬停");
    }
    
    /**
     * 拖拽元素
     */
    public void dragAndDrop(WebElement source, WebElement target) {
        Actions actions = new Actions(webDriver);
        actions.dragAndDrop(source, target).perform();
        log.debug("拖拽元素");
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
     * 获取元素CSS属性值
     */
    public String getCssValue(WebElement element, String propertyName) {
        return element.getCssValue(propertyName);
    }
    
    /**
     * 获取元素标签名
     */
    public String getTagName(WebElement element) {
        return element.getTagName();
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
     * 选中复选框或单选框
     */
    public void select(WebElement element) {
        if (!element.isSelected()) {
            element.click();
            log.debug("选中元素");
        }
    }
    
    /**
     * 取消选中复选框或单选框
     */
    public void deselect(WebElement element) {
        if (element.isSelected()) {
            element.click();
            log.debug("取消选中元素");
        }
    }
    
    /**
     * 选择下拉框选项（根据可见文本）
     */
    public void selectByVisibleText(WebElement selectElement, String visibleText) {
        Select select = new Select(selectElement);
        select.selectByVisibleText(visibleText);
        log.debug("选择下拉框选项: {}", visibleText);
    }
    
    /**
     * 选择下拉框选项（根据值）
     */
    public void selectByValue(WebElement selectElement, String value) {
        Select select = new Select(selectElement);
        select.selectByValue(value);
        log.debug("选择下拉框选项值: {}", value);
    }
    
    /**
     * 选择下拉框选项（根据索引）
     */
    public void selectByIndex(WebElement selectElement, int index) {
        Select select = new Select(selectElement);
        select.selectByIndex(index);
        log.debug("选择下拉框选项索引: {}", index);
    }
    
    /**
     * 获取下拉框所有选项
     */
    public List<WebElement> getSelectOptions(WebElement selectElement) {
        Select select = new Select(selectElement);
        return select.getOptions();
    }
    
    /**
     * 获取下拉框选中的选项
     */
    public WebElement getSelectedOption(WebElement selectElement) {
        Select select = new Select(selectElement);
        return select.getFirstSelectedOption();
    }
    
    /**
     * 获取下拉框选中的选项文本
     */
    public String getSelectedOptionText(WebElement selectElement) {
        Select select = new Select(selectElement);
        return select.getFirstSelectedOption().getText();
    }
    
    /**
     * 获取下拉框选中的选项值
     */
    public String getSelectedOptionValue(WebElement selectElement) {
        Select select = new Select(selectElement);
        return select.getFirstSelectedOption().getAttribute("value");
    }
    
    /**
     * 上传文件
     */
    public void uploadFile(WebElement fileInputElement, String filePath) {
        fileInputElement.sendKeys(filePath);
        log.debug("上传文件: {}", filePath);
    }
    
    /**
     * 提交表单
     */
    public void submit(WebElement formElement) {
        formElement.submit();
        log.debug("提交表单");
    }
    
    /**
     * 发送键盘按键
     */
    public void sendKeys(WebElement element, Keys key) {
        element.sendKeys(key);
        log.debug("发送键盘按键: {}", key);
    }
    
    /**
     * 发送组合键
     */
    public void sendKeys(WebElement element, CharSequence... keysToSend) {
        element.sendKeys(keysToSend);
        log.debug("发送组合键");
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
     * 滚动到元素位置（对齐到顶部）
     */
    public void scrollToElementTop(WebElement element) {
        ((org.openqa.selenium.JavascriptExecutor) webDriver)
                .executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'start'});", element);
        log.debug("滚动到元素位置（顶部对齐）");
    }
    
    /**
     * 滚动到元素位置（对齐到底部）
     */
    public void scrollToElementBottom(WebElement element) {
        ((org.openqa.selenium.JavascriptExecutor) webDriver)
                .executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'end'});", element);
        log.debug("滚动到元素位置（底部对齐）");
    }
    
    /**
     * 高亮元素（用于调试）
     */
    public void highlight(WebElement element) {
        String originalStyle = element.getAttribute("style");
        ((org.openqa.selenium.JavascriptExecutor) webDriver).executeScript(
                "arguments[0].setAttribute('style', arguments[1]);",
                element, "border: 3px solid red; background: yellow;");
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        ((org.openqa.selenium.JavascriptExecutor) webDriver).executeScript(
                "arguments[0].setAttribute('style', arguments[1]);",
                element, originalStyle);
        log.debug("高亮元素");
    }
    
    /**
     * 获取元素位置
     */
    public org.openqa.selenium.Point getLocation(WebElement element) {
        return element.getLocation();
    }
    
    /**
     * 获取元素大小
     */
    public org.openqa.selenium.Dimension getSize(WebElement element) {
        return element.getSize();
    }
    
    /**
     * 检查元素是否存在（不抛出异常）
     */
    public boolean exists(WebElement element) {
        try {
            return element != null && element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 检查元素是否存在（根据定位器）
     */
    public boolean exists(By by) {
        try {
            WebElement element = webDriver.findElement(by);
            return element != null && element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}

