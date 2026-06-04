package io.javafxboot.codegen.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.javafxboot.codegen.model.TableMeta;
import io.javafxboot.entity.Permission;
import io.javafxboot.entity.Role;
import io.javafxboot.entity.RolePermission;
import io.javafxboot.mapper.PermissionMapper;
import io.javafxboot.mapper.RoleMapper;
import io.javafxboot.mapper.RolePermissionMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class CodegenIntegrationService {

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    public boolean registerModulePermission(TableMeta table) {
        return ensurePermission(
                table.getPermissionCode(),
                table.getModuleName(),
                "/" + table.getClassNameLower(),
                table.getClassNameLower(),
                90);
    }

    public List<String> registerBatch(List<TableMeta> tables) {
        List<String> registered = new ArrayList<>();
        for (TableMeta table : tables) {
            if (registerModulePermission(table)) {
                registered.add(table.getPermissionCode());
            }
        }
        return registered;
    }

    public String buildIntegrationGuide(TableMeta table) {
        StringBuilder sb = new StringBuilder();
        sb.append("权限码: ").append(table.getPermissionCode()).append("\n\n");
        sb.append("## Main.fxml 菜单项\n");
        sb.append("<MenuItem mnemonicParsing=\"false\" onAction=\"#on")
                .append(table.getClassName()).append("ManageClick\" text=\"")
                .append(table.getModuleName()).append("\" />\n\n");
        sb.append("## MainCtrl 方法\n");
        sb.append("public void on").append(table.getClassName()).append("ManageClick(ActionEvent e) {\n");
        sb.append("    if (!permissionInterceptor.checkPermission(\"")
                .append(table.getPermissionCode()).append("\")) return;\n");
        sb.append("    ViewNavigator.show(").append(table.getClassName())
                .append("ManageView.class);\n");
        sb.append("}\n\n");
        sb.append("## 后续步骤\n");
        sb.append("1. Rebuild Project\n");
        sb.append("2. 将上述菜单与方法加入 Main.fxml / MainCtrl\n");
        sb.append("3. 重新登录或刷新权限后可见新菜单\n");
        return sb.toString();
    }

    private boolean ensurePermission(String code, String name, String path, String icon, int sortOrder) {
        Permission permission = findPermissionByCode(code);
        boolean created = false;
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
            created = true;
            log.info("已注册生成模块权限：{}（{}）", code, name);
        }
        Role adminRole = findRoleByCode("ADMIN");
        if (adminRole != null && permission.getId() != null) {
            grantRolePermissionIfMissing(adminRole.getId(), permission.getId());
        }
        return created;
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
    }
}
