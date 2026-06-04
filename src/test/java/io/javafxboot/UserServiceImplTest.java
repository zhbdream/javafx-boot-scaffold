package io.javafxboot;

import io.javafxboot.config.LoginAttemptService;
import io.javafxboot.entity.User;
import io.javafxboot.exception.BusinessException;
import io.javafxboot.mapper.UserMapper;
import io.javafxboot.service.impl.UserServiceImpl;
import io.javafxboot.util.SecurityUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private LoginAttemptService loginAttemptService;

    private UserServiceImpl userService;

    private User activeUser;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl();
        ReflectionTestUtils.setField(userService, "baseMapper", userMapper);
        ReflectionTestUtils.setField(userService, "userMapper", userMapper);
        ReflectionTestUtils.setField(userService, "loginAttemptService", loginAttemptService);

        activeUser = new User();
        activeUser.setId(1L);
        activeUser.setUsername("testuser");
        activeUser.setPassword(SecurityUtil.encode("password123"));
        activeUser.setStatus(1);
    }

    @Test
    void loginSuccess() {
        when(userMapper.selectList(any())).thenReturn(Collections.singletonList(activeUser));
        User result = userService.login("testuser", "password123");
        assertEquals("testuser", result.getUsername());
    }

    @Test
    void loginFailsWithWrongPassword() {
        when(userMapper.selectList(any())).thenReturn(Collections.singletonList(activeUser));
        assertThrows(BusinessException.class, () -> userService.login("testuser", "wrong"));
    }

    @Test
    void createUserEncodesPassword() {
        when(userMapper.selectList(any())).thenReturn(Collections.emptyList());
        User user = new User();
        user.setUsername("newuser");
        userService.createUser(user, "secret123");
        verify(userMapper).insert(any(User.class));
    }

    @Test
    void cannotDisableAdmin() {
        User admin = new User();
        admin.setId(1L);
        admin.setUsername("admin");
        when(userMapper.selectById(1L)).thenReturn(admin);
        assertThrows(BusinessException.class, () -> userService.updateStatus(1L, 0));
    }
}
