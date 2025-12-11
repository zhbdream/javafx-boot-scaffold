package io.javafxboot.util.selenium;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Cookie 管理工具类
 * 提供 Cookie 的增删改查功能
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Component
public class CookieUtil {
    
    @Autowired
    @org.springframework.context.annotation.Lazy
    private WebDriver webDriver;
    
    /**
     * 添加Cookie
     */
    public void addCookie(String name, String value) {
        Cookie cookie = new Cookie(name, value);
        webDriver.manage().addCookie(cookie);
        log.debug("添加Cookie: {} = {}", name, value);
    }
    
    /**
     * 添加Cookie（完整参数）
     */
    public void addCookie(String name, String value, String domain, String path, 
                         java.util.Date expiry, boolean isSecure, boolean isHttpOnly) {
        Cookie cookie = new Cookie.Builder(name, value)
                .domain(domain)
                .path(path)
                .expiresOn(expiry)
                .isSecure(isSecure)
                .isHttpOnly(isHttpOnly)
                .build();
        webDriver.manage().addCookie(cookie);
        log.debug("添加Cookie: {} = {}", name, value);
    }
    
    /**
     * 获取指定名称的Cookie
     */
    public Cookie getCookie(String name) {
        Cookie cookie = webDriver.manage().getCookieNamed(name);
        log.debug("获取Cookie: {} = {}", name, cookie != null ? cookie.getValue() : "null");
        return cookie;
    }
    
    /**
     * 获取所有Cookie
     */
    public Set<Cookie> getAllCookies() {
        Set<Cookie> cookies = webDriver.manage().getCookies();
        log.debug("获取所有Cookie，数量: {}", cookies.size());
        return cookies;
    }
    
    /**
     * 删除指定名称的Cookie
     */
    public void deleteCookie(String name) {
        webDriver.manage().deleteCookieNamed(name);
        log.debug("删除Cookie: {}", name);
    }
    
    /**
     * 删除指定Cookie对象
     */
    public void deleteCookie(Cookie cookie) {
        webDriver.manage().deleteCookie(cookie);
        log.debug("删除Cookie: {}", cookie.getName());
    }
    
    /**
     * 删除所有Cookie
     */
    public void deleteAllCookies() {
        webDriver.manage().deleteAllCookies();
        log.debug("删除所有Cookie");
    }
    
    /**
     * 检查Cookie是否存在
     */
    public boolean cookieExists(String name) {
        Cookie cookie = webDriver.manage().getCookieNamed(name);
        return cookie != null;
    }
    
    /**
     * 获取Cookie值
     */
    public String getCookieValue(String name) {
        Cookie cookie = getCookie(name);
        return cookie != null ? cookie.getValue() : null;
    }
    
    /**
     * 打印所有Cookie（用于调试）
     */
    public void printAllCookies() {
        Set<Cookie> cookies = getAllCookies();
        log.info("=== 所有Cookie ===");
        for (Cookie cookie : cookies) {
            log.info("Cookie: {} = {}, Domain: {}, Path: {}, Expiry: {}", 
                    cookie.getName(), cookie.getValue(), 
                    cookie.getDomain(), cookie.getPath(), cookie.getExpiry());
        }
    }
}

