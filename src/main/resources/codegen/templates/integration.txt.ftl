# ${moduleName} 代码生成集成说明

生成时间: ${date}
权限编码: ${permissionCode}

## 0. 生成文件清单

- entity/${className}.java
- mapper/${className}Mapper.java
- resources/mapper/${className}Mapper.xml  （resultMap 预留，CRUD 由 MyBatis Plus 提供）
- service/${className}Service.java / impl
- ctrl/${className}ManageCtrl.java
- view/${className}ManageView.java
- resources/fxml/${className}Manage.fxml

## 1. 注册权限（SQL 示例）

INSERT INTO sys_permission (permission_code, permission_name, permission_type, parent_id, path, sort_order, status)
VALUES ('${permissionCode}', '${moduleName}', 'MENU', 1, '/${classNameLower}', 99, 1);

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission WHERE permission_code = '${permissionCode}';

## 2. Main.fxml 菜单项

<MenuItem mnemonicParsing="false" onAction="#on${className}ManageClick" text="${moduleName}" />

## 3. MainCtrl 方法

public void on${className}ManageClick(ActionEvent e) {
    if (!permissionInterceptor.checkPermission("${permissionCode}")) return;
    ViewNavigator.show(${className}ManageView.class);
}

## 4. 重新编译

IDEA: Build -> Rebuild Project，然后重启应用。
