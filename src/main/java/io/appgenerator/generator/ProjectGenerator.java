package io.appgenerator.generator;

import io.appgenerator.config.ConfigLoader;
import io.appgenerator.config.ConfigModel;
import io.appgenerator.exception.GeneratorException;
import io.appgenerator.rendering.TemplateRenderer;
import io.appgenerator.template.TemplateLoader;
import io.appgenerator.template.TemplateMetadata;
import io.appgenerator.writer.ProjectWriter;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class ProjectGenerator {
    private final ConfigLoader configLoader = new ConfigLoader();
    private final TemplateLoader templateLoader = new TemplateLoader();
    private final TemplateRenderer renderer = new TemplateRenderer();

    public Path generate(Path outRoot, java.io.File xmlConfig) {
        ConfigModel.ApplicationGenerator cfg = configLoader.load(xmlConfig);
        TemplateMetadata meta = templateLoader.load(cfg.project.template);

        Path projectRoot = outRoot.resolve(cfg.project.name);
        ProjectWriter writer = new ProjectWriter(projectRoot);

        Map<String, Object> model = buildModel(cfg);

        if (meta.files == null || meta.files.isEmpty()) {
            throw new GeneratorException("Template defines no files");
        }

        for (String templatePath : meta.files) {
            // resource templatePath contains 'PACKAGE_PATH' token for package dirs
            String rendered = renderer.render(cfg.project.template, templatePath, model);
            String outRelative = templatePath.replace("PACKAGE_PATH", packagePath(cfg.project.rootPackage));
            if (outRelative.endsWith(".ftl")) outRelative = outRelative.substring(0, outRelative.length() - 4);
            writer.write(outRelative, rendered);
        }

        return projectRoot;
    }

    private Map<String, Object> buildModel(ConfigModel.ApplicationGenerator cfg) {
        Map<String, Object> m = new HashMap<>();
        m.put("projectName", cfg.project.name);
        m.put("package", cfg.project.rootPackage);
        m.put("packagePath", packagePath(cfg.project.rootPackage));
        m.put("spring", new HashMap<String, Object>());
        Map<String, Object> spring = (Map<String, Object>) m.get("spring");
        spring.put("boot", new HashMap<String, Object>());
        Map<String, Object> boot = (Map<String, Object>) spring.get("boot");
        boot.put("version", cfg.project.springBootVersion == null ? "3.5.0" : cfg.project.springBootVersion);
        m.put("javaVersion", cfg.project.javaVersion == null ? 21 : cfg.project.javaVersion);
        m.put("features", cfg.features);
        m.put("options", cfg.options);
        m.put("domain", cfg.domain);
        return m;
    }

    private String packagePath(String pkg) {
        return pkg == null ? "" : pkg.replace('.', '/');
    }
}

