package io.javafxboot.config;

import io.javafxboot.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class SessionManager {

    private static class SessionEntry {
        private final User user;
        private long expireAtMillis;

        SessionEntry(User user, long expireAtMillis) {
            this.user = user;
            this.expireAtMillis = expireAtMillis;
        }
    }

    private final Map<String, SessionEntry> sessionStore = new ConcurrentHashMap<>();
    private final Map<Long, String> userTokenMap = new ConcurrentHashMap<>();

    @Autowired
    private AppConfig appConfig;

    public String createSession(User user) {
        String oldToken = userTokenMap.get(user.getId());
        if (oldToken != null) {
            sessionStore.remove(oldToken);
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        sessionStore.put(token, new SessionEntry(user, nextExpireAt()));
        userTokenMap.put(user.getId(), token);

        log.info("用户 {} 登录成功，Token: {}", user.getUsername(), token);
        return token;
    }

    public User getUser(String token) {
        SessionEntry entry = sessionStore.get(token);
        return entry == null ? null : entry.user;
    }

    public void removeSession(String token) {
        SessionEntry entry = sessionStore.remove(token);
        if (entry != null) {
            userTokenMap.remove(entry.user.getId());
            log.info("用户 {} 退出登录", entry.user.getUsername());
        }
    }

    public boolean isValid(String token) {
        SessionEntry entry = sessionStore.get(token);
        if (entry == null) {
            return false;
        }
        if (System.currentTimeMillis() > entry.expireAtMillis) {
            removeSession(token);
            log.info("Session 已过期，Token: {}", token);
            return false;
        }
        return true;
    }

    /**
     * 滑动续期：有效操作时延长 Session
     */
    public void touch(String token) {
        SessionEntry entry = sessionStore.get(token);
        if (entry != null && System.currentTimeMillis() <= entry.expireAtMillis) {
            entry.expireAtMillis = nextExpireAt();
        }
    }

    public void clearAll() {
        sessionStore.clear();
        userTokenMap.clear();
        log.info("已清除所有 Session");
    }

    private long nextExpireAt() {
        int minutes = 120;
        if (appConfig.getSession() != null && appConfig.getSession().getTimeoutMinutes() != null) {
            minutes = appConfig.getSession().getTimeoutMinutes();
        }
        return System.currentTimeMillis() + minutes * 60_000L;
    }
}
