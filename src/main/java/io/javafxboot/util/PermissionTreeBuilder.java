package io.javafxboot.util;

import io.javafxboot.entity.Permission;
import javafx.scene.control.TreeItem;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 权限列表转树形结构
 */
public final class PermissionTreeBuilder {

    private PermissionTreeBuilder() {
    }

    public static TreeItem<Permission> buildRoot(List<Permission> permissions) {
        TreeItem<Permission> root = new TreeItem<>();
        root.setExpanded(true);
        if (permissions == null || permissions.isEmpty()) {
            return root;
        }

        Map<Long, TreeItem<Permission>> nodeMap = new HashMap<>();
        for (Permission permission : permissions) {
            TreeItem<Permission> node = new TreeItem<>(permission);
            node.setExpanded(true);
            nodeMap.put(permission.getId(), node);
        }

        for (Permission permission : permissions) {
            TreeItem<Permission> node = nodeMap.get(permission.getId());
            Long parentId = permission.getParentId();
            if (parentId == null || parentId == 0L || !nodeMap.containsKey(parentId)) {
                root.getChildren().add(node);
            } else {
                nodeMap.get(parentId).getChildren().add(node);
            }
        }
        return root;
    }
}
