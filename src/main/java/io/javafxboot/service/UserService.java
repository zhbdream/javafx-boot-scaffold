package io.javafxboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.javafxboot.entity.User;

import java.util.List;

public interface UserService extends IService<User> {

    User login(String username, String password);

    User getByUsername(String username);

    List<String> getUserPermissions(Long userId);

    boolean hasPermission(Long userId, String permissionCode);

    void updateLastLoginInfo(Long userId, String ip);

    List<User> listUsers(String keyword);

    void createUser(User user, String rawPassword);

    void updateUser(User user);

    void updateStatus(Long userId, Integer status);

    void resetPassword(Long userId, String newPassword);

    List<Long> getUserRoleIds(Long userId);

    void assignRoles(Long userId, List<Long> roleIds);
}
