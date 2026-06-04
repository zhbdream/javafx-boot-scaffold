package io.javafxboot.codegen.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GeneratedFile {
    private String relativePath;
    private String content;
}
