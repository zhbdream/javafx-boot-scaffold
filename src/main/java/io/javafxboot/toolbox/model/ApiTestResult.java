package io.javafxboot.toolbox.model;

import lombok.Data;

@Data
public class ApiTestResult {
    private int statusCode;
    private long costMs;
    private String responseHeaders;
    private String responseBody;
    private String errorMessage;

    public boolean isSuccess() {
        return errorMessage == null;
    }
}
