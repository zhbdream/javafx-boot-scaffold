package io.javafxboot.config;

import io.javafxboot.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Session 管理器（单机版，实际生产环境可使用 Redis）
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Component
public class SessionManager {
    
    /**
     * Session 存储（token -> User）
     */
    private static final Map<String, User> SESSION_STORE = new HashMap<>();
    
    /**
     * 用户ID -> Token 映射（用于单点登录）
     */
    private static final Map<Long, String> USER_TOKEN_MAP = new HashMap<>();
    
    /**
     * 创建 Session
     *
     * @param user 用户信息
     * @return Token
     */
    public String createSession(User user) {
        // 如果用户已登录，先清除旧 Session
        String oldToken = USER_TOKEN_MAP.get(user.getId());
        if (oldToken != null) {
            SESSION_STORE.remove(oldToken);
        }
        
        // 创建新 Session
        String token = UUID.randomUUID().toString().replace("-", "");
        SESSION_STORE.put(token, user);
        USER_TOKEN_MAP.put(user.getId(), token);
        
        log.info("用户 {} 登录成功，Token: {}", user.getUsername(), token);
        return token;
    }
    
    /**
     * 获取 Session 中的用户
     *
     * @param token Token
     * @return 用户信息，如果不存在返回 null
     */
    public User getUser(String token) {
        return SESSION_STORE.get(token);
    }
    
    /**
     * 移除 Session
     *
     * @param token Token
     */
    public void removeSession(String token) {
        User user = SESSION_STORE.remove(token);
        if (user != null) {
            USER_TOKEN_MAP.remove(user.getId());
            log.info("用户 {} 退出登录", user.getUsername());
        }
    }
    
    /**
     * 检查 Token 是否有效
     *
     * @param token Token
     * @return 是否有效
     */
    public boolean isValid(String token) {
        return SESSION_STORE.containsKey(token);
    }
    
    /**
     * 清除所有 Session（用于系统维护）
     */
    public void clearAll() {
        SESSION_STORE.clear();
        USER_TOKEN_MAP.clear();
        log.info("已清除所有 Session");
    }
}

