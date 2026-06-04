package io.javafxboot.config;

import io.javafxboot.entity.User;
import org.springframework.stereotype.Component;

/**
 * 当前登录用户上下文（替代 Controller 静态变量）
 */
@Component
public class UserContext {

    private User currentUser;
    private String currentToken;

    public void setSession(User user, String token) {
        this.currentUser = user;
        this.currentToken = token;
    }

    public void setGuestUser(User user) {
        this.currentUser = user;
        this.currentToken = "guest-token";
    }

    public void clear() {
        this.currentUser = null;
        this.currentToken = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public String getCurrentToken() {
        return currentToken;
    }

    public boolean hasToken() {
        return currentToken != null;
    }
}
