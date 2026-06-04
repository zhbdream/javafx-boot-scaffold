package io.javafxboot.config;

import io.javafxboot.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录失败次数限制（内存版，防暴力破解）
 */
@Slf4j
@Component
public class LoginAttemptService {

    private static class AttemptRecord {
        int failCount;
        LocalDateTime lockUntil;
    }

    private final Map<String, AttemptRecord> records = new ConcurrentHashMap<>();

    @Autowired
    private AppConfig appConfig;

    public void checkNotLocked(String username) {
        if (username == null || username.trim().isEmpty()) {
            return;
        }
        AttemptRecord record = records.get(username.trim().toLowerCase());
        if (record == null || record.lockUntil == null) {
            return;
        }
        if (LocalDateTime.now().isBefore(record.lockUntil)) {
            long minutes = java.time.Duration.between(LocalDateTime.now(), record.lockUntil).toMinutes() + 1;
            throw new BusinessException("登录失败次数过多，请 " + minutes + " 分钟后再试");
        }
        record.lockUntil = null;
        record.failCount = 0;
    }

    public void onSuccess(String username) {
        if (username != null) {
            records.remove(username.trim().toLowerCase());
        }
    }

    public void onFailure(String username) {
        if (username == null || username.trim().isEmpty()) {
            return;
        }
        String key = username.trim().toLowerCase();
        int maxAttempts = resolveMaxAttempts();
        int lockMinutes = resolveLockMinutes();

        AttemptRecord record = records.computeIfAbsent(key, k -> new AttemptRecord());
        record.failCount++;
        if (record.failCount >= maxAttempts) {
            record.lockUntil = LocalDateTime.now().plusMinutes(lockMinutes);
            log.warn("用户 {} 登录失败 {} 次，锁定 {} 分钟", username, record.failCount, lockMinutes);
        }
    }

    public int remainingAttempts(String username) {
        if (username == null) {
            return resolveMaxAttempts();
        }
        AttemptRecord record = records.get(username.trim().toLowerCase());
        if (record == null) {
            return resolveMaxAttempts();
        }
        return Math.max(0, resolveMaxAttempts() - record.failCount);
    }

    private int resolveMaxAttempts() {
        if (appConfig.getLogin() == null || appConfig.getLogin().getMaxAttempts() == null) {
            return 5;
        }
        return appConfig.getLogin().getMaxAttempts();
    }

    private int resolveLockMinutes() {
        if (appConfig.getLogin() == null || appConfig.getLogin().getLockMinutes() == null) {
            return 15;
        }
        return appConfig.getLogin().getLockMinutes();
    }
}
