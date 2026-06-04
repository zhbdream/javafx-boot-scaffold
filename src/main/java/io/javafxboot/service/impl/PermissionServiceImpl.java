package io.javafxboot.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.javafxboot.entity.Permission;
import io.javafxboot.entity.RolePermission;
import io.javafxboot.exception.BusinessException;
import io.javafxboot.mapper.PermissionMapper;
import io.javafxboot.mapper.RolePermissionMapper;
import io.javafxboot.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Override
    public List<Permission> listAll() {
        return list(new LambdaQueryWrapper<Permission>().orderByAsc(Permission::getSortOrder, Permission::getId));
    }

    @Override
    @io.javafxboot.annotation.Log(module = "权限管理", operateType = "INSERT")
    public void createPermission(Permission permission) {
        if (permission == null || StrUtil.isBlank(permission.getPermissionCode())) {
            throw new BusinessException("权限编码不能为空");
        }
        if (StrUtil.isBlank(permission.getPermissionName())) {
            throw new BusinessException("权限名称不能为空");
        }
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getPermissionCode, permission.getPermissionCode().trim());
        if (count(wrapper) > 0) {
            throw new BusinessException("权限编码已存在");
        }
        permission.setPermissionCode(permission.getPermissionCode().trim());
        permission.setPermissionName(permission.getPermissionName().trim());
        if (permission.getPermissionType() == null) {
            permission.setPermissionType("MENU");
        }
        if (permission.getParentId() == null) {
            permission.setParentId(0L);
        }
        if (permission.getSortOrder() == null) {
            permission.setSortOrder(0);
        }
        if (permission.getStatus() == null) {
            permission.setStatus(1);
        }
        save(permission);
    }

    @Override
    @io.javafxboot.annotation.Log(module = "权限管理", operateType = "UPDATE")
    public void updatePermission(Permission permission) {
        if (permission == null || permission.getId() == null) {
            throw new BusinessException("权限ID不能为空");
        }
        if (getById(permission.getId()) == null) {
            throw new BusinessException("权限不存在");
        }
        Permission update = new Permission();
        update.setId(permission.getId());
        update.setPermissionName(permission.getPermissionName());
        update.setPermissionType(permission.getPermissionType());
        update.setParentId(permission.getParentId());
        update.setPath(permission.getPath());
        update.setIcon(permission.getIcon());
        update.setSortOrder(permission.getSortOrder());
        update.setDescription(permission.getDescription());
        if (permission.getParentId() != null) {
            update.setParentId(permission.getParentId());
        }
        updateById(update);
    }

    @Override
    @io.javafxboot.annotation.Log(module = "权限管理", operateType = "UPDATE", saveRequestParam = false)
    public void updateStatus(Long permissionId, Integer status) {
        if (permissionId == null || status == null) {
            throw new BusinessException("参数不完整");
        }
        if (getById(permissionId) == null) {
            throw new BusinessException("权限不存在");
        }
        Permission update = new Permission();
        update.setId(permissionId);
        update.setStatus(status);
        updateById(update);
    }

    @Override
    @io.javafxboot.annotation.Log(module = "权限管理", operateType = "DELETE")
    public void deletePermission(Long permissionId) {
        if (permissionId == null) {
            throw new BusinessException("权限ID不能为空");
        }
        Permission existing = getById(permissionId);
        if (existing == null) {
            throw new BusinessException("权限不存在");
        }
        if ("SYSTEM".equals(existing.getPermissionCode())) {
            throw new BusinessException("不能删除系统内置权限");
        }
        LambdaQueryWrapper<Permission> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(Permission::getParentId, permissionId);
        if (count(childWrapper) > 0) {
            throw new BusinessException("存在子权限，请先删除或移动子权限");
        }
        removeById(permissionId);
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getPermissionId, permissionId);
        rolePermissionMapper.delete(wrapper);
    }
}
