package io.javafxboot.codegen.util;

import cn.hutool.core.util.StrUtil;

public final class CodegenNamingUtil {

    private CodegenNamingUtil() {
    }

    public static String tableToClassName(String tableName) {
        if (StrUtil.isBlank(tableName)) {
            return "Entity";
        }
        String name = tableName.toLowerCase();
        if (name.startsWith("sys_")) {
            name = name.substring(4);
        }
        if (name.startsWith("t_")) {
            name = name.substring(2);
        }
        return toUpperCamel(name);
    }

    public static String toFieldName(String columnName) {
        if (StrUtil.isBlank(columnName)) {
            return columnName;
        }
        StringBuilder sb = new StringBuilder();
        boolean upper = false;
        for (char c : columnName.toCharArray()) {
            if (c == '_') {
                upper = true;
                continue;
            }
            if (sb.length() == 0) {
                sb.append(Character.toLowerCase(c));
            } else if (upper) {
                sb.append(Character.toUpperCase(c));
                upper = false;
            } else {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString();
    }

    public static String toColumnVarName(String fieldName) {
        if (StrUtil.isBlank(fieldName)) {
            return "colField";
        }
        return "col" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
    }

    public static String classToPermissionCode(String className) {
        return StrUtil.toUnderlineCase(className).toUpperCase() + "_MANAGE";
    }

    public static String firstLower(String className) {
        if (StrUtil.isBlank(className)) {
            return className;
        }
        return Character.toLowerCase(className.charAt(0)) + className.substring(1);
    }

    private static String toUpperCamel(String snake) {
        StringBuilder sb = new StringBuilder();
        boolean upper = true;
        for (char c : snake.toCharArray()) {
            if (c == '_') {
                upper = true;
                continue;
            }
            sb.append(upper ? Character.toUpperCase(c) : c);
            upper = false;
        }
        return sb.toString();
    }
}
