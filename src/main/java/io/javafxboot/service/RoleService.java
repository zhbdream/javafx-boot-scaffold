package io.javafxboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.javafxboot.entity.Role;

import java.util.List;

public interface RoleService extends IService<Role> {

    List<Role> listAll();

    void createRole(Role role);

    void updateRole(Role role);

    void updateStatus(Long roleId, Integer status);

    void deleteRole(Long roleId);

    List<Long> getPermissionIdsByRoleId(Long roleId);

    void assignPermissions(Long roleId, List<Long> permissionIds);
}
