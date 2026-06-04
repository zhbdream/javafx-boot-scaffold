package io.javafxboot.dbbrowser.util;

public final class SqlIdentifierUtil {

    private SqlIdentifierUtil() {
    }

    public static String quote(String identifier, String databaseProduct) {
        if (identifier == null) {
            throw new IllegalArgumentException("标识符不能为空");
        }
        String product = databaseProduct == null ? "" : databaseProduct.toLowerCase();
        if (product.contains("mysql")) {
            return "`" + identifier.replace("`", "``") + "`";
        }
        return "\"" + identifier.replace("\"", "\"\"") + "\"";
    }
}
