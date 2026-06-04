package io.javafxboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.javafxboot.entity.Permission;

import java.util.List;

public interface PermissionService extends IService<Permission> {

    List<Permission> listAll();

    void createPermission(Permission permission);

    void updatePermission(Permission permission);

    void updateStatus(Long permissionId, Integer status);

    void deletePermission(Long permissionId);
}
