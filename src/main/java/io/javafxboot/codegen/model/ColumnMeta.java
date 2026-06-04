package io.javafxboot.codegen.model;

import lombok.Data;

@Data
public class ColumnMeta {
    private String columnName;
    private String fieldName;
    private String javaType;
    private String javaTypeSimple;
    private String columnComment;
    private String dbType;
    private boolean primaryKey;
    private boolean nullable;
    /** TableColumn fx:id，如 colUsername */
    private String columnVarName;
    /** 表单 Label 文本 */
    private String label;
}
