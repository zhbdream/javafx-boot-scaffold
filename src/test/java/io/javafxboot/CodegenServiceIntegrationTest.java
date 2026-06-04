package io.javafxboot;

import io.javafxboot.codegen.model.CodegenConfig;
import io.javafxboot.codegen.model.TableMeta;
import io.javafxboot.codegen.service.CodegenService;
import io.javafxboot.codegen.service.DatabaseMetaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "selenium.enabled=false")
@ActiveProfiles("demo")
class CodegenServiceIntegrationTest {

    @Autowired
    private DatabaseMetaService databaseMetaService;

    @Autowired
    private CodegenService codegenService;

    @Test
    void previewGeneratesNineFiles() {
        TableMeta table = databaseMetaService.loadTableMeta("sys_role");
        CodegenConfig config = new CodegenConfig();
        config.setProjectRoot(System.getProperty("java.io.tmpdir"));
        config.setWriteToSrc(false);
        assertEquals(9, codegenService.preview(table, config).size());
    }

    @Test
    void generatedMapperXmlContainsKeywordQueryWhenAvailable() {
        TableMeta table = databaseMetaService.loadTableMeta("sys_user");
        CodegenConfig config = new CodegenConfig();
        config.setProjectRoot(System.getProperty("java.io.tmpdir"));
        String xml = codegenService.preview(table, config).stream()
                .filter(f -> f.getRelativePath().endsWith("Mapper.xml"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("mapper xml missing"))
                .getContent();
        assertTrue(xml.contains("selectPageByKeyword"));
    }
}
