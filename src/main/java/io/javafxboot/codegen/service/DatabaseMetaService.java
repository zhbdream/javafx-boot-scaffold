package io.javafxboot.codegen.service;

import cn.hutool.core.util.StrUtil;
import io.javafxboot.codegen.model.ColumnMeta;
import io.javafxboot.codegen.model.TableMeta;
import io.javafxboot.codegen.util.CodegenNamingUtil;
import io.javafxboot.codegen.util.JavaTypeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class DatabaseMetaService {

    @Autowired
    private DataSource dataSource;

    public List<String> listTables() {
        List<String> tables = new ArrayList<>();
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            String catalog = conn.getCatalog();
            String schema = resolveSchema(conn);
            try (ResultSet rs = meta.getTables(catalog, schema, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    String name = rs.getString("TABLE_NAME");
                    if (StrUtil.isNotBlank(name)) {
                        tables.add(name);
                    }
                }
            }
        } catch (Exception e) {
            log.error("读取数据表列表失败", e);
            throw new RuntimeException("读取数据表列表失败: " + e.getMessage(), e);
        }
        tables.sort(String::compareToIgnoreCase);
        return tables;
    }

    public TableMeta loadTableMeta(String tableName) {
        try (Connection conn = dataSource.getConnection()) {
            Map<String, String> comments = loadColumnComments(conn, tableName);
            String tableComment = loadTableComment(conn, tableName);

            TableMeta table = new TableMeta();
            table.setTableName(tableName);
            table.setTableComment(tableComment);
            String className = CodegenNamingUtil.tableToClassName(tableName);
            table.setClassName(className);
            table.setClassNameLower(CodegenNamingUtil.firstLower(className));
            table.setManageClassName(className + "Manage");
            table.setFxmlFileName(className + "Manage.fxml");
            table.setModuleName(StrUtil.isNotBlank(tableComment) ? tableComment : className + "管理");
            table.setPermissionCode(CodegenNamingUtil.classToPermissionCode(className));

            DatabaseMetaData meta = conn.getMetaData();
            String catalog = conn.getCatalog();
            String schema = resolveSchema(conn);

            List<String> pkColumns = new ArrayList<>();
            try (ResultSet pk = meta.getPrimaryKeys(catalog, schema, tableName)) {
                while (pk.next()) {
                    pkColumns.add(pk.getString("COLUMN_NAME"));
                }
            }

            try (ResultSet rs = meta.getColumns(catalog, schema, tableName, "%")) {
                while (rs.next()) {
                    ColumnMeta col = new ColumnMeta();
                    String columnName = rs.getString("COLUMN_NAME");
                    col.setColumnName(columnName);
                    col.setFieldName(CodegenNamingUtil.toFieldName(columnName));
                    col.setDbType(rs.getString("TYPE_NAME"));
                    int size = rs.getInt("COLUMN_SIZE");
                    col.setJavaType(JavaTypeMapper.toJavaType(col.getDbType(), size));
                    col.setJavaTypeSimple(JavaTypeMapper.simpleName(col.getJavaType()));
                    col.setNullable("YES".equalsIgnoreCase(rs.getString("IS_NULLABLE")));
                    col.setPrimaryKey(pkColumns.contains(columnName));
                    col.setColumnComment(comments.getOrDefault(columnName, columnName));
                    col.setColumnVarName(CodegenNamingUtil.toColumnVarName(col.getFieldName()));
                    col.setLabel(StrUtil.isNotBlank(col.getColumnComment()) ? col.getColumnComment() : col.getFieldName());
                    table.getColumns().add(col);
                    if (col.isPrimaryKey()) {
                        table.setPrimaryKeyColumn(col);
                    }
                }
            }

            for (ColumnMeta col : table.getColumns()) {
                if (!JavaTypeMapper.isListSkipColumn(col.getFieldName())) {
                    table.getListColumns().add(col);
                }
                if (!JavaTypeMapper.isFormSkipColumn(col.getFieldName()) && !"password".equals(col.getFieldName())) {
                    table.getFormColumns().add(col);
                }
                if (table.getKeywordColumn() == null && "String".equals(col.getJavaType())
                        && !col.isPrimaryKey() && !"password".equals(col.getFieldName())) {
                    table.setKeywordColumn(col);
                }
            }
            if (table.getListColumns().isEmpty() && !table.getColumns().isEmpty()) {
                table.getListColumns().addAll(table.getColumns());
            }
            return table;
        } catch (Exception e) {
            log.error("读取表结构失败: {}", tableName, e);
            throw new RuntimeException("读取表结构失败: " + e.getMessage(), e);
        }
    }

    private Map<String, String> loadColumnComments(Connection conn, String tableName) throws Exception {
        Map<String, String> map = new HashMap<>();
        String product = conn.getMetaData().getDatabaseProductName().toLowerCase();
        if (product.contains("mysql")) {
            String sql = "SELECT COLUMN_NAME, COLUMN_COMMENT FROM information_schema.COLUMNS "
                    + "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, conn.getCatalog());
                ps.setString(2, tableName);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        map.put(rs.getString("COLUMN_NAME"), rs.getString("COLUMN_COMMENT"));
                    }
                }
            }
        }
        return map;
    }

    private String loadTableComment(Connection conn, String tableName) {
        try {
            String product = conn.getMetaData().getDatabaseProductName().toLowerCase();
            if (product.contains("mysql")) {
                String sql = "SELECT TABLE_COMMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, conn.getCatalog());
                    ps.setString(2, tableName);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            return rs.getString("TABLE_COMMENT");
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.debug("读取表注释失败: {}", tableName);
        }
        return null;
    }

    private String resolveSchema(Connection conn) throws Exception {
        String product = conn.getMetaData().getDatabaseProductName().toLowerCase();
        if (product.contains("h2")) {
            return "PUBLIC";
        }
        return conn.getSchema();
    }
}
