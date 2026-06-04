package io.javafxboot.codegen.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class TableMeta {
    private String tableName;
    private String tableComment;
    private String className;
    private String classNameLower;
    private String moduleName;
    private String permissionCode;
    private String manageClassName;
    private String fxmlFileName;
    private List<ColumnMeta> columns = new ArrayList<>();
    /** 表格展示列（排除 password 等） */
    private List<ColumnMeta> listColumns = new ArrayList<>();
    /** 表单编辑列（排除 id、审计字段） */
    private List<ColumnMeta> formColumns = new ArrayList<>();
    /** 关键字搜索列（第一个字符串列） */
    private ColumnMeta keywordColumn;
    private ColumnMeta primaryKeyColumn;
}
