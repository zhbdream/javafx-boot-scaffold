package io.javafxboot.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.javafxboot.entity.User;
import io.javafxboot.mapper.UserMapper;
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
    
    @Override
    @io.javafxboot.annotation.Log(module = "用户管理", operateType = "SELECT", saveRequestParam = false)
    public User login(String username, String password) {
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
            throw new io.javafxboot.exception.BusinessException("用户名或密码不能为空");
        }
        
        // 查询用户
        User user = getByUsername(username);
        if (user == null) {
            throw new io.javafxboot.exception.BusinessException("用户名或密码错误");
        }
        
        // 验证密码
        String dbPassword = user.getPassword();
        if (dbPassword != null) {
            // 去除可能的空格和换行符
            dbPassword = dbPassword.trim();
        }
        log.info("验证密码 - 用户名: {}, 输入密码长度: {}, 数据库密码哈希长度: {}", 
                username, password != null ? password.length() : 0, 
                dbPassword != null ? dbPassword.length() : 0);
        log.info("数据库密码哈希值: [{}]", dbPassword);
        log.info("密码哈希值格式检查 - 是否以$2a$开头: {}", dbPassword != null && dbPassword.startsWith("$2a$"));
        log.info("密码哈希值格式检查 - 长度: {}", dbPassword != null ? dbPassword.length() : 0);
        
        boolean passwordMatches = SecurityUtil.matches(password, dbPassword);
        log.info("密码验证结果: {}", passwordMatches);
        if (!passwordMatches) {
            log.warn("用户 {} 登录失败：密码不匹配", username);
            throw new io.javafxboot.exception.BusinessException("用户名或密码错误");
        }
        
        // 检查用户状态
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new io.javafxboot.exception.BusinessException("用户已被禁用");
        }
        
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
}

