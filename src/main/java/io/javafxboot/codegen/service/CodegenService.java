package io.javafxboot.codegen.service;

import cn.hutool.core.util.StrUtil;
import io.javafxboot.codegen.engine.TemplateEngine;
import io.javafxboot.codegen.model.CodegenConfig;
import io.javafxboot.codegen.model.GeneratedFile;
import io.javafxboot.codegen.model.TableMeta;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class CodegenService {

    @Autowired
    private TemplateEngine templateEngine;

    @Autowired
    private CodegenIntegrationService codegenIntegrationService;

    public List<GeneratedFile> preview(TableMeta table, CodegenConfig config) {
        return renderAll(table, config);
    }

    public List<String> generate(TableMeta table, CodegenConfig config) {
        List<GeneratedFile> files = renderAll(table, config);
        List<String> written = writeFiles(files, config);
        if (config.isAutoRegisterPermission()) {
            codegenIntegrationService.registerModulePermission(table);
        }
        return written;
    }

    public List<String> generateBatch(List<TableMeta> tables, CodegenConfig config) {
        List<String> written = new ArrayList<>();
        for (TableMeta table : tables) {
            written.addAll(generate(table, config));
        }
        return written;
    }

    private List<String> writeFiles(List<GeneratedFile> files, CodegenConfig config) {
        List<String> written = new ArrayList<>();
        String root = resolveOutputRoot(config);
        for (GeneratedFile file : files) {
            Path path = Paths.get(root, file.getRelativePath());
            try {
                Files.createDirectories(path.getParent());
                Files.write(path, file.getContent().getBytes(StandardCharsets.UTF_8));
                written.add(path.toString());
                log.info("代码已生成: {}", path);
            } catch (Exception e) {
                throw new RuntimeException("写入文件失败: " + path + " - " + e.getMessage(), e);
            }
        }
        return written;
    }

    private List<GeneratedFile> renderAll(TableMeta table, CodegenConfig config) {
        Map<String, Object> model = buildModel(table, config);
        List<GeneratedFile> files = new ArrayList<>();
        String pkgPath = config.getBasePackage().replace('.', '/');

        files.add(file("src/main/java/" + pkgPath + "/entity/" + table.getClassName() + ".java",
                templateEngine.render("entity.ftl", model)));
        files.add(file("src/main/java/" + pkgPath + "/mapper/" + table.getClassName() + "Mapper.java",
                templateEngine.render("mapper.ftl", model)));
        files.add(file("src/main/resources/mapper/" + table.getClassName() + "Mapper.xml",
                templateEngine.render("mapperXml.ftl", model)));
        files.add(file("src/main/java/" + pkgPath + "/service/" + table.getClassName() + "Service.java",
                templateEngine.render("service.ftl", model)));
        files.add(file("src/main/java/" + pkgPath + "/service/impl/" + table.getClassName() + "ServiceImpl.java",
                templateEngine.render("serviceImpl.ftl", model)));
        files.add(file("src/main/java/" + pkgPath + "/ctrl/" + table.getClassName() + "ManageCtrl.java",
                templateEngine.render("ctrl.ftl", model)));
        files.add(file("src/main/java/" + pkgPath + "/view/" + table.getClassName() + "ManageView.java",
                templateEngine.render("view.ftl", model)));
        files.add(file("src/main/resources/fxml/" + table.getFxmlFileName(),
                templateEngine.render("fxml.ftl", model)));
        files.add(file("codegen-output/" + table.getClassName() + "-integration.txt",
                templateEngine.render("integration.txt.ftl", model)));
        return files;
    }

    private Map<String, Object> buildModel(TableMeta table, CodegenConfig config) {
        Map<String, Object> model = new HashMap<>();
        model.put("author", config.getAuthor());
        model.put("date", LocalDate.now().toString());
        model.put("basePackage", config.getBasePackage());
        model.put("table", table);
        model.put("className", table.getClassName());
        model.put("classNameLower", table.getClassNameLower());
        model.put("moduleName", table.getModuleName());
        model.put("permissionCode", table.getPermissionCode());
        model.put("tableName", table.getTableName());
        return model;
    }

    private GeneratedFile file(String relativePath, String content) {
        return new GeneratedFile(relativePath.replace('/', File.separatorChar), content);
    }

    private String resolveOutputRoot(CodegenConfig config) {
        String root = config.getProjectRoot();
        if (StrUtil.isBlank(root)) {
            root = System.getProperty("user.dir");
        }
        if (config.isWriteToSrc()) {
            return root;
        }
        return Paths.get(root, "generated").toString();
    }
}
