package io.javafxboot.codegen.engine;

import freemarker.template.Configuration;
import freemarker.template.Template;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.StringWriter;
import java.util.Map;

@Slf4j
@Component
public class TemplateEngine {

    private Configuration configuration;

    @PostConstruct
    public void init() {
        configuration = new Configuration(Configuration.VERSION_2_3_32);
        configuration.setClassLoaderForTemplateLoading(getClass().getClassLoader(), "codegen/templates");
        configuration.setDefaultEncoding("UTF-8");
        configuration.setNumberFormat("computer");
    }

    public String render(String templateName, Map<String, Object> model) {
        try {
            Template template = configuration.getTemplate(templateName);
            StringWriter writer = new StringWriter();
            template.process(model, writer);
            return writer.toString();
        } catch (Exception e) {
            log.error("模板渲染失败: {}", templateName, e);
            throw new RuntimeException("模板渲染失败: " + templateName + " - " + e.getMessage(), e);
        }
    }
}
