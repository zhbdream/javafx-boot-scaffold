package io.javafxboot.dbbrowser.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ColumnStat {
    private String columnName;
    private String label;
    private String statType;
    private String value;
}
