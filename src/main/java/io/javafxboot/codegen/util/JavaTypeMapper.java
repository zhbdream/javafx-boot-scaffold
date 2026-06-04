package io.javafxboot.codegen.util;

import cn.hutool.core.util.StrUtil;

public final class JavaTypeMapper {

    private JavaTypeMapper() {
    }

    public static String toJavaType(String dbType, int columnSize) {
        if (StrUtil.isBlank(dbType)) {
            return "String";
        }
        String type = dbType.toLowerCase();
        if (type.contains("bigint")) {
            return "Long";
        }
        if (type.contains("int") || type.equals("integer") || type.equals("mediumint") || type.equals("smallint") || type.equals("tinyint")) {
            return columnSize == 1 ? "Integer" : "Integer";
        }
        if (type.contains("decimal") || type.contains("numeric") || type.contains("double") || type.contains("float") || type.contains("real")) {
            return "java.math.BigDecimal";
        }
        if (type.contains("bit") || type.contains("boolean")) {
            return "Boolean";
        }
        if (type.contains("date") && !type.contains("datetime") && !type.contains("timestamp")) {
            return "java.time.LocalDate";
        }
        if (type.contains("datetime") || type.contains("timestamp")) {
            return "java.time.LocalDateTime";
        }
        if (type.contains("time")) {
            return "java.time.LocalTime";
        }
        if (type.contains("blob") || type.contains("binary")) {
            return "byte[]";
        }
        return "String";
    }

    public static String simpleName(String javaType) {
        if (javaType == null) {
            return "String";
        }
        int idx = javaType.lastIndexOf('.');
        return idx >= 0 ? javaType.substring(idx + 1) : javaType;
    }

    public static boolean isFormSkipColumn(String fieldName) {
        return "id".equals(fieldName)
                || "createTime".equals(fieldName)
                || "updateTime".equals(fieldName)
                || "createBy".equals(fieldName)
                || "updateBy".equals(fieldName)
                || "deleted".equals(fieldName);
    }

    public static boolean isListSkipColumn(String fieldName) {
        return "password".equals(fieldName) || isFormSkipColumn(fieldName);
    }
}
