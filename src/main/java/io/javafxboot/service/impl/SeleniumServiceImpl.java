package io.javafxboot.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Selenium 服务实现类
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Service
@ConditionalOnBean(WebDriver.class)
public class SeleniumServiceImpl implements io.javafxboot.service.SeleniumService {
    
    @Autowired
    @org.springframework.context.annotation.Lazy
    private WebDriver webDriver;
    
    @Override
    public void openUrl(String url) {
        log.info("打开URL: {}", url);
        webDriver.get(url);
    }
    
    @Override
    public WebElement findElementById(String id) {
        return webDriver.findElement(By.id(id));
    }
    
    @Override
    public WebElement findElementByClassName(String className) {
        return webDriver.findElement(By.className(className));
    }
    
    @Override
    public WebElement findElementByTagName(String tagName) {
        return webDriver.findElement(By.tagName(tagName));
    }
    
    @Override
    public WebElement findElementByXPath(String xpath) {
        return webDriver.findElement(By.xpath(xpath));
    }
    
    @Override
    public WebElement findElementByCssSelector(String cssSelector) {
        return webDriver.findElement(By.cssSelector(cssSelector));
    }
    
    @Override
    public List<WebElement> findElementsByXPath(String xpath) {
        return webDriver.findElements(By.xpath(xpath));
    }
    
    @Override
    public List<WebElement> findElementsByCssSelector(String cssSelector) {
        return webDriver.findElements(By.cssSelector(cssSelector));
    }
    
    @Override
    public void inputText(WebElement element, String text) {
        element.clear();
        element.sendKeys(text);
        log.debug("输入文本: {}", text);
    }
    
    @Override
    public void click(WebElement element) {
        element.click();
        log.debug("点击元素");
    }
    
    @Override
    public String getTitle() {
        return webDriver.getTitle();
    }
    
    @Override
    public String getCurrentUrl() {
        return webDriver.getCurrentUrl();
    }
    
    @Override
    public String getPageSource() {
        return webDriver.getPageSource();
    }
    
    @Override
    public void refresh() {
        webDriver.navigate().refresh();
        log.debug("刷新页面");
    }
    
    @Override
    public void back() {
        webDriver.navigate().back();
        log.debug("返回上一页");
    }
    
    @Override
    public void forward() {
        webDriver.navigate().forward();
        log.debug("前进下一页");
    }
    
    @Override
    public void close() {
        webDriver.quit();
        log.info("关闭浏览器");
    }
    
    @Override
    public WebDriver getWebDriver() {
        return webDriver;
    }
}

