package io.javafxboot.codegen.model;

import lombok.Data;

@Data
public class CodegenConfig {
    private String author = "codegen";
    private String basePackage = "io.javafxboot";
    private boolean writeToSrc = false;
    private boolean autoRegisterPermission = false;
    private String projectRoot;
}
