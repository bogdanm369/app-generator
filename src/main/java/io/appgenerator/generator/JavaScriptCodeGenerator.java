package io.appgenerator.generator;

import io.appgenerator.config.ConfigModel;
import io.appgenerator.template.TemplateLoader;
import io.appgenerator.template.TemplateMetadata;
import io.appgenerator.rendering.TemplateRenderer;
import io.appgenerator.writer.ProjectWriter;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class JavaScriptCodeGenerator implements CodeGenerator {
    private final TemplateRenderer renderer = new TemplateRenderer();
    private final TemplateLoader templateLoader = new TemplateLoader();

    @Override
    public Path generate(Path outputRoot, ConfigModel.ApplicationGenerator config) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Path projectRoot = outputRoot.resolve(dateStr + "_" + config.project.name);
        
        ProjectWriter writer = new ProjectWriter(projectRoot);
        TemplateMetadata meta = templateLoader.load(config.project.template);
        Map<String, Object> model = buildModel(config);

        for (String templatePath : meta.files) {
            String rendered = renderer.render(config.project.template, templatePath, model);
            String outRelative = templatePath;
            if (outRelative.endsWith(".ftl")) outRelative = outRelative.substring(0, outRelative.length() - 4);
            writer.write(outRelative, rendered);
        }
        
        return projectRoot;
    }

    private Map<String, Object> buildModel(ConfigModel.ApplicationGenerator cfg) {
        Map<String, Object> m = new HashMap<>();
        m.put("projectName", cfg.project.name);
        m.put("features", cfg.features);
        m.put("components", cfg.components);
        m.put("buildTool", "npm");
        m.put("language", "javascript");
        return m;
    }
}
