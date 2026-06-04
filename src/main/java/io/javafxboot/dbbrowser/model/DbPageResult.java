package io.javafxboot.dbbrowser.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Data
public class DbPageResult {
    private long total;
    private int page;
    private int pageSize;
    private List<Map<String, Object>> rows = new ArrayList<>();

    public static Map<String, Object> newRow() {
        return new LinkedHashMap<>();
    }
}
