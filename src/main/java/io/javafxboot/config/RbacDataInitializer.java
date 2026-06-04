package io.javafxboot.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.javafxboot.entity.Permission;
import io.javafxboot.entity.Role;
import io.javafxboot.entity.RolePermission;
import io.javafxboot.mapper.PermissionMapper;
import io.javafxboot.mapper.RoleMapper;
import io.javafxboot.mapper.RolePermissionMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class RbacDataInitializer implements ApplicationRunner {

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Value("${app.init-rbac-data:true}")
    private boolean initRbacData;

    @Override
    public void run(ApplicationArguments args) {
        if (!initRbacData) {
            return;
        }
        ensurePermission("OPERATE_LOG", "操作日志", "/system/log", "log", 4);
        ensurePermission("CODE_GEN", "代码生成", "/devtools/codegen", "codegen", 5);
        ensurePermission("DB_BROWSER", "数据库浏览器", "/devtools/db-browser", "database", 6);
        ensureRootPermission("TOOLBOX", "工具箱", "/toolbox", "toolbox", 3);
        ensureRootPermission("SSH_OPS", "运维中心", "/ops/ssh", "server", 5);
    }

    private void ensureRootPermission(String code, String name, String path, String icon, int sortOrder) {
        Permission permission = findPermissionByCode(code);
        if (permission == null) {
            permission = new Permission();
            permission.setPermissionCode(code);
            permission.setPermissionName(name);
            permission.setPermissionType("MENU");
            permission.setParentId(0L);
            permission.setPath(path);
            permission.setIcon(icon);
            permission.setSortOrder(sortOrder);
            permission.setStatus(1);
            permissionMapper.insert(permission);
            log.info("已补全缺失权限：{}（{}）", code, name);
        }
        Role adminRole = findRoleByCode("ADMIN");
        if (adminRole != null && permission.getId() != null) {
            grantRolePermissionIfMissing(adminRole.getId(), permission.getId());
        }
    }

    private void ensurePermission(String code, String name, String path, String icon, int sortOrder) {
        Permission permission = findPermissionByCode(code);
        if (permission == null) {
            Permission system = findPermissionByCode("SYSTEM");
            permission = new Permission();
            permission.setPermissionCode(code);
            permission.setPermissionName(name);
            permission.setPermissionType("MENU");
            permission.setParentId(system == null ? 0L : system.getId());
            permission.setPath(path);
            permission.setIcon(icon);
            permission.setSortOrder(sortOrder);
            permission.setStatus(1);
            permissionMapper.insert(permission);
            log.info("已补全缺失权限：{}（{}）", code, name);
        }

        Role adminRole = findRoleByCode("ADMIN");
        if (adminRole != null && permission.getId() != null) {
            grantRolePermissionIfMissing(adminRole.getId(), permission.getId());
        }
    }

    private Permission findPermissionByCode(String code) {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getPermissionCode, code);
        return permissionMapper.selectOne(wrapper);
    }

    private Role findRoleByCode(String code) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getRoleCode, code);
        return roleMapper.selectOne(wrapper);
    }

    private void grantRolePermissionIfMissing(Long roleId, Long permissionId) {
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getRoleId, roleId)
                .eq(RolePermission::getPermissionId, permissionId);
        if (rolePermissionMapper.selectCount(wrapper) > 0) {
            return;
        }
        RolePermission rp = new RolePermission();
        rp.setRoleId(roleId);
        rp.setPermissionId(permissionId);
        rp.setCreateTime(LocalDateTime.now());
        rolePermissionMapper.insert(rp);
        log.info("已为 ADMIN 角色授予权限 id={}", permissionId);
    }
}
