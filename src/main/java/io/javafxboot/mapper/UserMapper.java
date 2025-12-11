package io.javafxboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.javafxboot.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户 Mapper
 *
 * @author ceadeal
 * @date 2024
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据用户名查询用户（包含角色信息）
     */
    User selectByUsernameWithRoles(@Param("username") String username);
    
    /**
     * 根据用户ID查询权限列表
     */
    List<String> selectPermissionsByUserId(@Param("userId") Long userId);
}

