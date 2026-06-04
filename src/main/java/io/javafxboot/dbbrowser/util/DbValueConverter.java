package io.javafxboot.dbbrowser.util;

import io.javafxboot.codegen.model.ColumnMeta;
import io.javafxboot.util.DateUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public final class DbValueConverter {

    private DbValueConverter() {
    }

    public static Object parse(ColumnMeta column, String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        String value = text.trim();
        String type = column.getJavaTypeSimple();
        try {
            switch (type) {
                case "String":
                    return value;
                case "Long":
                    return Long.valueOf(value);
                case "Integer":
                    return Integer.valueOf(value);
                case "Boolean":
                    return "1".equals(value) || "true".equalsIgnoreCase(value);
                case "BigDecimal":
                    return new BigDecimal(value);
                case "LocalDate":
                    return DateUtil.parseDate(value);
                case "LocalDateTime":
                    return DateUtil.parseDateTime(value);
                default:
                    return value;
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new IllegalArgumentException(column.getLabel() + " 格式不正确");
        }
    }

    public static String format(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof LocalDateTime) {
            return DateUtil.format((LocalDateTime) value);
        }
        if (value instanceof LocalDate) {
            return DateUtil.format((LocalDate) value);
        }
        return String.valueOf(value);
    }

    public static boolean isNumericColumn(ColumnMeta column) {
        String type = column.getDbType() == null ? "" : column.getDbType().toLowerCase();
        return type.contains("int") || type.contains("decimal") || type.contains("numeric")
                || type.contains("double") || type.contains("float") || type.contains("real")
                || type.contains("number");
    }

    public static boolean isDateColumn(ColumnMeta column) {
        String type = column.getDbType() == null ? "" : column.getDbType().toLowerCase();
        return type.contains("date") || type.contains("time");
    }
}
