package io.javafxboot.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.javafxboot.entity.Role;
import io.javafxboot.entity.RolePermission;
import io.javafxboot.exception.BusinessException;
import io.javafxboot.mapper.RoleMapper;
import io.javafxboot.mapper.RolePermissionMapper;
import io.javafxboot.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Override
    public List<Role> listAll() {
        return list(new LambdaQueryWrapper<Role>().orderByAsc(Role::getId));
    }

    @Override
    @io.javafxboot.annotation.Log(module = "角色管理", operateType = "INSERT")
    public void createRole(Role role) {
        if (role == null || StrUtil.isBlank(role.getRoleCode())) {
            throw new BusinessException("角色编码不能为空");
        }
        if (StrUtil.isBlank(role.getRoleName())) {
            throw new BusinessException("角色名称不能为空");
        }
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getRoleCode, role.getRoleCode().trim());
        if (count(wrapper) > 0) {
            throw new BusinessException("角色编码已存在");
        }
        role.setRoleCode(role.getRoleCode().trim());
        role.setRoleName(role.getRoleName().trim());
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        save(role);
    }

    @Override
    @io.javafxboot.annotation.Log(module = "角色管理", operateType = "UPDATE")
    public void updateRole(Role role) {
        if (role == null || role.getId() == null) {
            throw new BusinessException("角色ID不能为空");
        }
        Role existing = getById(role.getId());
        if (existing == null) {
            throw new BusinessException("角色不存在");
        }
        Role update = new Role();
        update.setId(role.getId());
        update.setRoleName(role.getRoleName());
        update.setDescription(role.getDescription());
        updateById(update);
    }

    @Override
    @io.javafxboot.annotation.Log(module = "角色管理", operateType = "UPDATE", saveRequestParam = false)
    public void updateStatus(Long roleId, Integer status) {
        if (roleId == null || status == null) {
            throw new BusinessException("参数不完整");
        }
        Role existing = getById(roleId);
        if (existing == null) {
            throw new BusinessException("角色不存在");
        }
        if ("ADMIN".equals(existing.getRoleCode()) && status == 0) {
            throw new BusinessException("不能禁用管理员角色");
        }
        Role update = new Role();
        update.setId(roleId);
        update.setStatus(status);
        updateById(update);
    }

    @Override
    @io.javafxboot.annotation.Log(module = "角色管理", operateType = "DELETE")
    public void deleteRole(Long roleId) {
        if (roleId == null) {
            throw new BusinessException("角色ID不能为空");
        }
        Role existing = getById(roleId);
        if (existing == null) {
            throw new BusinessException("角色不存在");
        }
        if ("ADMIN".equals(existing.getRoleCode())) {
            throw new BusinessException("不能删除管理员角色");
        }
        removeById(roleId);
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getRoleId, roleId);
        rolePermissionMapper.delete(wrapper);
    }

    @Override
    public List<Long> getPermissionIdsByRoleId(Long roleId) {
        if (roleId == null) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getRoleId, roleId);
        return rolePermissionMapper.selectList(wrapper).stream()
                .map(RolePermission::getPermissionId)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @io.javafxboot.annotation.Log(module = "角色管理", operateType = "UPDATE")
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        if (roleId == null) {
            throw new BusinessException("角色ID不能为空");
        }
        if (getById(roleId) == null) {
            throw new BusinessException("角色不存在");
        }
        LambdaQueryWrapper<RolePermission> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(RolePermission::getRoleId, roleId);
        rolePermissionMapper.delete(deleteWrapper);

        if (permissionIds == null || permissionIds.isEmpty()) {
            return;
        }
        for (Long permissionId : permissionIds) {
            RolePermission rp = new RolePermission();
            rp.setRoleId(roleId);
            rp.setPermissionId(permissionId);
            rp.setCreateTime(LocalDateTime.now());
            rolePermissionMapper.insert(rp);
        }
    }
}
