package io.javafxboot.dbbrowser.service;

import cn.hutool.core.util.StrUtil;
import io.javafxboot.codegen.model.ColumnMeta;
import io.javafxboot.codegen.model.TableMeta;
import io.javafxboot.codegen.service.DatabaseMetaService;
import io.javafxboot.dbbrowser.model.ColumnStat;
import io.javafxboot.dbbrowser.model.DbPageResult;
import io.javafxboot.dbbrowser.util.DbValueConverter;
import io.javafxboot.dbbrowser.util.SqlIdentifierUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class DbBrowserService {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private DatabaseMetaService databaseMetaService;

    public TableMeta loadTable(String tableName) {
        assertKnownTable(tableName);
        return databaseMetaService.loadTableMeta(tableName);
    }

    public DbPageResult queryPage(String tableName, int page, int pageSize) {
        assertKnownTable(tableName);
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1) {
            pageSize = 20;
        }
        try (Connection conn = dataSource.getConnection()) {
            String product = conn.getMetaData().getDatabaseProductName();
            String table = SqlIdentifierUtil.quote(tableName, product);
            long total = countRows(conn, table);
            DbPageResult result = new DbPageResult();
            result.setTotal(total);
            result.setPage(page);
            result.setPageSize(pageSize);
            if (total == 0) {
                return result;
            }
            int offset = (page - 1) * pageSize;
            String sql = "SELECT * FROM " + table + " LIMIT ? OFFSET ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, pageSize);
                ps.setInt(2, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    result.setRows(readRows(rs));
                }
            }
            return result;
        } catch (Exception e) {
            log.error("分页查询失败: {}", tableName, e);
            throw new RuntimeException("查询失败: " + e.getMessage(), e);
        }
    }

    public void insertRow(String tableName, Map<String, Object> values) {
        TableMeta meta = loadTable(tableName);
        List<ColumnMeta> columns = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        for (ColumnMeta column : meta.getColumns()) {
            if (column.isPrimaryKey() && isEmpty(values.get(column.getColumnName()))) {
                continue;
            }
            Object value = values.get(column.getColumnName());
            if (value == null && !column.isNullable()) {
                throw new IllegalArgumentException(column.getLabel() + " 不能为空");
            }
            columns.add(column);
            params.add(value);
        }
        if (columns.isEmpty()) {
            throw new IllegalArgumentException("没有可插入的字段");
        }
        executeUpdate(meta, buildInsertSql(meta, columns), params);
    }

    public void updateRow(String tableName, Map<String, Object> values) {
        TableMeta meta = loadTable(tableName);
        if (meta.getPrimaryKeyColumn() == null) {
            throw new IllegalArgumentException("该表没有主键，无法更新");
        }
        String pkName = meta.getPrimaryKeyColumn().getColumnName();
        Object pkValue = values.get(pkName);
        if (isEmpty(pkValue)) {
            throw new IllegalArgumentException("主键不能为空");
        }
        List<ColumnMeta> columns = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        for (ColumnMeta column : meta.getColumns()) {
            if (column.isPrimaryKey()) {
                continue;
            }
            if (!values.containsKey(column.getColumnName())) {
                continue;
            }
            columns.add(column);
            params.add(values.get(column.getColumnName()));
        }
        if (columns.isEmpty()) {
            throw new IllegalArgumentException("没有可更新的字段");
        }
        params.add(pkValue);
        executeUpdate(meta, buildUpdateSql(meta, columns), params);
    }

    public void deleteRow(String tableName, Object primaryKeyValue) {
        TableMeta meta = loadTable(tableName);
        if (meta.getPrimaryKeyColumn() == null) {
            throw new IllegalArgumentException("该表没有主键，无法删除");
        }
        if (isEmpty(primaryKeyValue)) {
            throw new IllegalArgumentException("主键不能为空");
        }
        try (Connection conn = dataSource.getConnection()) {
            String product = conn.getMetaData().getDatabaseProductName();
            String table = SqlIdentifierUtil.quote(tableName, product);
            String pk = SqlIdentifierUtil.quote(meta.getPrimaryKeyColumn().getColumnName(), product);
            String sql = "DELETE FROM " + table + " WHERE " + pk + " = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setObject(1, primaryKeyValue);
                ps.executeUpdate();
            }
        } catch (Exception e) {
            log.error("删除失败: {}", tableName, e);
            throw new RuntimeException("删除失败: " + e.getMessage(), e);
        }
    }

    public List<ColumnStat> computeStats(String tableName) {
        TableMeta meta = loadTable(tableName);
        List<ColumnStat> stats = new ArrayList<>();
        try (Connection conn = dataSource.getConnection()) {
            String product = conn.getMetaData().getDatabaseProductName();
            String table = SqlIdentifierUtil.quote(tableName, product);
            stats.add(new ColumnStat("*", "表", "总行数", String.valueOf(countRows(conn, table))));
            for (ColumnMeta column : meta.getColumns()) {
                String col = SqlIdentifierUtil.quote(column.getColumnName(), product);
                if (DbValueConverter.isNumericColumn(column)) {
                    appendAggregateStats(conn, stats, table, col, column);
                } else if (DbValueConverter.isDateColumn(column)) {
                    appendMinMaxStats(conn, stats, table, col, column, false);
                }
            }
        } catch (Exception e) {
            log.error("统计失败: {}", tableName, e);
            throw new RuntimeException("统计失败: " + e.getMessage(), e);
        }
        return stats;
    }

    private void appendAggregateStats(Connection conn, List<ColumnStat> stats, String table,
                                      String col, ColumnMeta column) throws Exception {
        String sql = "SELECT COUNT(" + col + "), MIN(" + col + "), MAX(" + col + "), AVG(" + col + "), SUM(" + col + ") FROM " + table;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                stats.add(new ColumnStat(column.getColumnName(), column.getLabel(), "非空数", formatNumber(rs.getObject(1))));
                stats.add(new ColumnStat(column.getColumnName(), column.getLabel(), "最小值", formatNumber(rs.getObject(2))));
                stats.add(new ColumnStat(column.getColumnName(), column.getLabel(), "最大值", formatNumber(rs.getObject(3))));
                stats.add(new ColumnStat(column.getColumnName(), column.getLabel(), "平均值", formatNumber(rs.getObject(4))));
                stats.add(new ColumnStat(column.getColumnName(), column.getLabel(), "合计", formatNumber(rs.getObject(5))));
            }
        }
    }

    private void appendMinMaxStats(Connection conn, List<ColumnStat> stats, String table,
                                   String col, ColumnMeta column, boolean includeCount) throws Exception {
        String sql = "SELECT MIN(" + col + "), MAX(" + col + ")" + (includeCount ? ", COUNT(" + col + ")" : "") + " FROM " + table;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                stats.add(new ColumnStat(column.getColumnName(), column.getLabel(), "最早", DbValueConverter.format(rs.getObject(1))));
                stats.add(new ColumnStat(column.getColumnName(), column.getLabel(), "最晚", DbValueConverter.format(rs.getObject(2))));
                if (includeCount) {
                    stats.add(new ColumnStat(column.getColumnName(), column.getLabel(), "非空数", formatNumber(rs.getObject(3))));
                }
            }
        }
    }

    private long countRows(Connection conn, String quotedTable) throws Exception {
        String sql = "SELECT COUNT(*) FROM " + quotedTable;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        }
    }

    private List<Map<String, Object>> readRows(ResultSet rs) throws Exception {
        List<Map<String, Object>> rows = new ArrayList<>();
        ResultSetMetaData meta = rs.getMetaData();
        int count = meta.getColumnCount();
        while (rs.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= count; i++) {
                row.put(meta.getColumnLabel(i), rs.getObject(i));
            }
            rows.add(row);
        }
        return rows;
    }

    private void executeUpdate(TableMeta meta, String sql, List<Object> params) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ps.executeUpdate();
        } catch (Exception e) {
            log.error("执行更新失败: {}", meta.getTableName(), e);
            throw new RuntimeException("保存失败: " + e.getMessage(), e);
        }
    }

    private String buildInsertSql(TableMeta meta, List<ColumnMeta> columns) {
        try (Connection conn = dataSource.getConnection()) {
            String product = conn.getMetaData().getDatabaseProductName();
            String table = SqlIdentifierUtil.quote(meta.getTableName(), product);
            StringBuilder cols = new StringBuilder();
            StringBuilder placeholders = new StringBuilder();
            for (int i = 0; i < columns.size(); i++) {
                if (i > 0) {
                    cols.append(", ");
                    placeholders.append(", ");
                }
                cols.append(SqlIdentifierUtil.quote(columns.get(i).getColumnName(), product));
                placeholders.append("?");
            }
            return "INSERT INTO " + table + " (" + cols + ") VALUES (" + placeholders + ")";
        } catch (Exception e) {
            throw new RuntimeException("构建 INSERT 语句失败: " + e.getMessage(), e);
        }
    }

    private String buildUpdateSql(TableMeta meta, List<ColumnMeta> columns) {
        try (Connection conn = dataSource.getConnection()) {
            String product = conn.getMetaData().getDatabaseProductName();
            String table = SqlIdentifierUtil.quote(meta.getTableName(), product);
            String pk = SqlIdentifierUtil.quote(meta.getPrimaryKeyColumn().getColumnName(), product);
            StringBuilder setClause = new StringBuilder();
            for (int i = 0; i < columns.size(); i++) {
                if (i > 0) {
                    setClause.append(", ");
                }
                setClause.append(SqlIdentifierUtil.quote(columns.get(i).getColumnName(), product)).append(" = ?");
            }
            return "UPDATE " + table + " SET " + setClause + " WHERE " + pk + " = ?";
        } catch (Exception e) {
            throw new RuntimeException("构建 UPDATE 语句失败: " + e.getMessage(), e);
        }
    }

    private void assertKnownTable(String tableName) {
        if (StrUtil.isBlank(tableName)) {
            throw new IllegalArgumentException("表名不能为空");
        }
        if (!databaseMetaService.listTables().contains(tableName)) {
            throw new IllegalArgumentException("未知数据表: " + tableName);
        }
    }

    private boolean isEmpty(Object value) {
        return value == null || (value instanceof String && ((String) value).trim().isEmpty());
    }

    private String formatNumber(Object value) {
        return value == null ? "-" : String.valueOf(value);
    }
}
