package io.javafxboot.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.javafxboot.entity.User;
import io.javafxboot.mapper.UserMapper;
import io.javafxboot.config.LoginAttemptService;
import io.javafxboot.service.UserRoleService;
import io.javafxboot.service.UserService;
import io.javafxboot.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务实现类
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRoleService userRoleService;

    @Autowired
    private LoginAttemptService loginAttemptService;
    
    @Override
    @io.javafxboot.annotation.Log(module = "用户管理", operateType = "SELECT", saveRequestParam = false)
    public User login(String username, String password) {
        loginAttemptService.checkNotLocked(username);

        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
            throw new io.javafxboot.exception.BusinessException("用户名或密码不能为空");
        }
        
        User user = getByUsername(username);
        if (user == null) {
            loginAttemptService.onFailure(username);
            throw new io.javafxboot.exception.BusinessException("用户名或密码错误");
        }
        
        String dbPassword = user.getPassword();
        if (dbPassword != null) {
            dbPassword = dbPassword.trim();
        }
        if (!SecurityUtil.matches(password, dbPassword)) {
            log.warn("用户 {} 登录失败：密码不匹配", username);
            loginAttemptService.onFailure(username);
            throw new io.javafxboot.exception.BusinessException("用户名或密码错误");
        }
        
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new io.javafxboot.exception.BusinessException("用户已被禁用");
        }

        loginAttemptService.onSuccess(username);
        return user;
    }
    
    @Override
    public User getByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return getOne(wrapper);
    }
    
    @Override
    public List<String> getUserPermissions(Long userId) {
        return userMapper.selectPermissionsByUserId(userId);
    }
    
    @Override
    public boolean hasPermission(Long userId, String permissionCode) {
        List<String> permissions = getUserPermissions(userId);
        return permissions != null && permissions.contains(permissionCode);
    }
    
    @Override
    public void updateLastLoginInfo(Long userId, String ip) {
        User user = new User();
        user.setId(userId);
        user.setLastLoginTime(LocalDateTime.now());
        user.setLastLoginIp(ip);
        updateById(user);
    }

    @Override
    public List<User> listUsers(String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getEmail, keyword));
        }
        wrapper.orderByDesc(User::getId);
        List<User> users = list(wrapper);
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    @Override
    @io.javafxboot.annotation.Log(module = "用户管理", operateType = "INSERT")
    public void createUser(User user, String rawPassword) {
        if (user == null || StrUtil.isBlank(user.getUsername())) {
            throw new io.javafxboot.exception.BusinessException("用户名不能为空");
        }
        if (StrUtil.isBlank(rawPassword)) {
            throw new io.javafxboot.exception.BusinessException("密码不能为空");
        }
        if (getByUsername(user.getUsername()) != null) {
            throw new io.javafxboot.exception.BusinessException("用户名已存在");
        }
        user.setPassword(SecurityUtil.encode(rawPassword));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        save(user);
    }

    @Override
    @io.javafxboot.annotation.Log(module = "用户管理", operateType = "UPDATE")
    public void updateUser(User user) {
        if (user == null || user.getId() == null) {
            throw new io.javafxboot.exception.BusinessException("用户ID不能为空");
        }
        User existing = getById(user.getId());
        if (existing == null) {
            throw new io.javafxboot.exception.BusinessException("用户不存在");
        }
        User update = new User();
        update.setId(user.getId());
        update.setNickname(user.getNickname());
        update.setEmail(user.getEmail());
        update.setPhone(user.getPhone());
        updateById(update);
    }

    @Override
    @io.javafxboot.annotation.Log(module = "用户管理", operateType = "UPDATE", saveRequestParam = false)
    public void updateStatus(Long userId, Integer status) {
        if (userId == null || status == null) {
            throw new io.javafxboot.exception.BusinessException("参数不完整");
        }
        User existing = getById(userId);
        if (existing == null) {
            throw new io.javafxboot.exception.BusinessException("用户不存在");
        }
        if ("admin".equals(existing.getUsername()) && status == 0) {
            throw new io.javafxboot.exception.BusinessException("不能禁用管理员账号");
        }
        User update = new User();
        update.setId(userId);
        update.setStatus(status);
        updateById(update);
    }

    @Override
    @io.javafxboot.annotation.Log(module = "用户管理", operateType = "UPDATE", saveRequestParam = false)
    public void resetPassword(Long userId, String newPassword) {
        if (userId == null || StrUtil.isBlank(newPassword)) {
            throw new io.javafxboot.exception.BusinessException("参数不完整");
        }
        if (getById(userId) == null) {
            throw new io.javafxboot.exception.BusinessException("用户不存在");
        }
        User update = new User();
        update.setId(userId);
        update.setPassword(SecurityUtil.encode(newPassword));
        updateById(update);
    }

    @Override
    public List<Long> getUserRoleIds(Long userId) {
        return userRoleService.getRoleIdsByUserId(userId);
    }

    @Override
    @io.javafxboot.annotation.Log(module = "用户管理", operateType = "UPDATE")
    public void assignRoles(Long userId, List<Long> roleIds) {
        if (userId == null) {
            throw new io.javafxboot.exception.BusinessException("用户ID不能为空");
        }
        if (getById(userId) == null) {
            throw new io.javafxboot.exception.BusinessException("用户不存在");
        }
        userRoleService.assignRoles(userId, roleIds);
    }
}

