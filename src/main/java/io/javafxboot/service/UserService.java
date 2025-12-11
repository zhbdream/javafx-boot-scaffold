package io.javafxboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.javafxboot.entity.User;

import java.util.List;

/**
 * 用户服务接口
 *
 * @author ceadeal
 * @date 2024
 */
public interface UserService extends IService<User> {
    
    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 用户信息
     */
    User login(String username, String password);
    
    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    User getByUsername(String username);
    
    /**
     * 获取用户权限列表
     *
     * @param userId 用户ID
     * @return 权限编码列表
     */
    List<String> getUserPermissions(Long userId);
    
    /**
     * 检查用户是否有指定权限
     *
     * @param userId         用户ID
     * @param permissionCode 权限编码
     * @return 是否有权限
     */
    boolean hasPermission(Long userId, String permissionCode);
    
    /**
     * 更新最后登录信息
     *
     * @param userId 用户ID
     * @param ip     登录IP
     */
    void updateLastLoginInfo(Long userId, String ip);
}

