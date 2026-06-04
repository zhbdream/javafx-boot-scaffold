package io.javafxboot;

import io.javafxboot.config.AppConfig;
import io.javafxboot.config.LoginAttemptService;
import io.javafxboot.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoginAttemptServiceTest {

    private LoginAttemptService loginAttemptService;
    private AppConfig appConfig;

    @BeforeEach
    void setUp() {
        loginAttemptService = new LoginAttemptService();
        appConfig = new AppConfig();
        appConfig.getLogin().setMaxAttempts(3);
        appConfig.getLogin().setLockMinutes(10);
        ReflectionTestUtils.setField(loginAttemptService, "appConfig", appConfig);
    }

    @Test
    void locksAfterMaxAttempts() {
        String user = "testuser";
        loginAttemptService.onFailure(user);
        loginAttemptService.onFailure(user);
        loginAttemptService.onFailure(user);
        assertThrows(BusinessException.class, () -> loginAttemptService.checkNotLocked(user));
    }

    @Test
    void successClearsAttempts() {
        String user = "testuser";
        loginAttemptService.onFailure(user);
        loginAttemptService.onFailure(user);
        loginAttemptService.onSuccess(user);
        assertDoesNotThrow(() -> loginAttemptService.checkNotLocked(user));
    }
}
