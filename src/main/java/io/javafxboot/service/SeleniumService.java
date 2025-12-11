package io.javafxboot.service;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Selenium 服务接口
 *
 * @author ceadeal
 * @date 2024
 */
public interface SeleniumService {
    
    /**
     * 打开指定URL
     *
     * @param url URL地址
     */
    void openUrl(String url);
    
    /**
     * 根据ID查找元素
     *
     * @param id 元素ID
     * @return WebElement
     */
    WebElement findElementById(String id);
    
    /**
     * 根据类名查找元素
     *
     * @param className 类名
     * @return WebElement
     */
    WebElement findElementByClassName(String className);
    
    /**
     * 根据标签名查找元素
     *
     * @param tagName 标签名
     * @return WebElement
     */
    WebElement findElementByTagName(String tagName);
    
    /**
     * 根据XPath查找元素
     *
     * @param xpath XPath表达式
     * @return WebElement
     */
    WebElement findElementByXPath(String xpath);
    
    /**
     * 根据CSS选择器查找元素
     *
     * @param cssSelector CSS选择器
     * @return WebElement
     */
    WebElement findElementByCssSelector(String cssSelector);
    
    /**
     * 根据XPath查找所有元素
     *
     * @param xpath XPath表达式
     * @return 元素列表
     */
    List<WebElement> findElementsByXPath(String xpath);
    
    /**
     * 根据CSS选择器查找所有元素
     *
     * @param cssSelector CSS选择器
     * @return 元素列表
     */
    List<WebElement> findElementsByCssSelector(String cssSelector);
    
    /**
     * 输入文本
     *
     * @param element 元素
     * @param text    文本
     */
    void inputText(WebElement element, String text);
    
    /**
     * 点击元素
     *
     * @param element 元素
     */
    void click(WebElement element);
    
    /**
     * 获取页面标题
     *
     * @return 页面标题
     */
    String getTitle();
    
    /**
     * 获取当前URL
     *
     * @return URL
     */
    String getCurrentUrl();
    
    /**
     * 获取页面源码
     *
     * @return 页面源码
     */
    String getPageSource();
    
    /**
     * 刷新页面
     */
    void refresh();
    
    /**
     * 返回上一页
     */
    void back();
    
    /**
     * 前进下一页
     */
    void forward();
    
    /**
     * 关闭浏览器
     */
    void close();
    
    /**
     * 获取 WebDriver 实例（用于高级操作）
     *
     * @return WebDriver
     */
    WebDriver getWebDriver();
}

