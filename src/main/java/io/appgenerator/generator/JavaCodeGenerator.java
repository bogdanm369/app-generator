package io.appgenerator.generator;

import io.appgenerator.config.ConfigModel;
import io.appgenerator.rendering.TemplateRenderer;
import io.appgenerator.template.TemplateLoader;
import io.appgenerator.template.TemplateMetadata;
import io.appgenerator.writer.ProjectWriter;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class JavaCodeGenerator implements CodeGenerator {
    private final TemplateRenderer renderer = new TemplateRenderer();
    private final TemplateLoader templateLoader = new TemplateLoader();

    @Override
    public Path generate(Path outputRoot, ConfigModel.ApplicationGenerator config) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Path projectRoot = outputRoot.resolve(dateStr + "_" + config.project.name);
        
        ProjectWriter writer = new ProjectWriter(projectRoot);
        TemplateMetadata meta = templateLoader.load(config.project.template);
        Map<String, Object> baseModel = buildModel(config);

        // Generate static files from template
        for (String templatePath : meta.files) {
            String rendered = renderer.render(config.project.template, templatePath, baseModel);
            String outRelative = templatePath.replace("PACKAGE_PATH", packagePath(config.project.rootPackage));
            if (outRelative.endsWith(".ftl")) outRelative = outRelative.substring(0, outRelative.length() - 4);
            writer.write(outRelative, rendered);
        }

        // Generate component files dynamically
        if (config.components != null) {
            for (ConfigModel.Component comp : config.components) {
                generateComponent(writer, config, baseModel, comp);
            }
        }
        
        return projectRoot;
    }

    private void generateComponent(ProjectWriter writer, ConfigModel.ApplicationGenerator config, 
                                   Map<String, Object> baseModel, ConfigModel.Component component) {
        Map<String, Object> model = new HashMap<>(baseModel);
        model.put("componentName", component.name);
        model.put("baseName", extractBaseName(component.name));
        
        // Build injected dependencies from ref attribute
        if (component.ref != null && !component.ref.trim().isEmpty()) {
            model.put("injectedDependencies", buildDependencies(config, component.ref));
        }
        
        String templatePath;
        String outPath;
        
        switch (component.type.toLowerCase()) {
            case "controller":
                templatePath = "src/main/java/PACKAGE_PATH/controller/component.ftl";
                outPath = "src/main/java/" + baseModel.get("packagePath") + "/controller/" + component.name + ".java";
                break;
            case "service":
                templatePath = "src/main/java/PACKAGE_PATH/service/component.ftl";
                outPath = "src/main/java/" + baseModel.get("packagePath") + "/" + 
                    packagePath((String)baseModel.get("servicePackage")).replace(packagePath(config.project.rootPackage) + "/", "") + 
                    "/" + component.name + ".java";
                break;
            case "entity":
                templatePath = "src/main/java/PACKAGE_PATH/entity/component.ftl";
                outPath = "src/main/java/" + baseModel.get("packagePath") + "/entity/" + component.name + ".java";
                break;
            case "repository":
                templatePath = "src/main/java/PACKAGE_PATH/repository/component.ftl";
                outPath = "src/main/java/" + baseModel.get("packagePath") + "/" + 
                    packagePath((String)baseModel.get("repositoryPackage")).replace(packagePath(config.project.rootPackage) + "/", "") + 
                    "/" + component.name + ".java";
                break;
            default:
                return;
        }
        
        String rendered = renderer.render(config.project.template, templatePath, model);
        writer.write(outPath, rendered);
    }

    private String extractBaseName(String componentName) {
        String[] suffixes = {"Controller", "Service", "Repository", "Entity"};
        for (String suffix : suffixes) {
            if (componentName.endsWith(suffix)) {
                return componentName.substring(0, componentName.length() - suffix.length());
            }
        }
        return componentName;
    }

    private java.util.List<Map<String, String>> buildDependencies(ConfigModel.ApplicationGenerator config, String refStr) {
        java.util.List<Map<String, String>> deps = new java.util.ArrayList<>();
        String[] refs = refStr.trim().split("\\s+");
        
        for (String refName : refs) {
            ConfigModel.Component refComp = findComponent(config, refName);
            if (refComp != null) {
                Map<String, String> dep = new HashMap<>();
                dep.put("className", refName);
                dep.put("fieldName", toLowerCamelCase(refName));
                
                switch (refComp.type.toLowerCase()) {
                    case "service":
                        dep.put("packageName", (String)buildModel(config).get("servicePackage"));
                        break;
                    case "repository":
                        dep.put("packageName", (String)buildModel(config).get("repositoryPackage"));
                        break;
                    case "entity":
                        dep.put("packageName", config.project.rootPackage + ".entity");
                        break;
                    case "controller":
                        dep.put("packageName", (String)buildModel(config).get("controllerPackage"));
                        break;
                    default:
                        dep.put("packageName", config.project.rootPackage);
                }
                deps.add(dep);
            }
        }
        return deps;
    }

    private ConfigModel.Component findComponent(ConfigModel.ApplicationGenerator config, String name) {
        if (config.components == null) return null;
        for (ConfigModel.Component c : config.components) {
            if (c.name.equals(name)) return c;
        }
        return null;
    }

    private String toLowerCamelCase(String name) {
        if (name == null || name.isEmpty()) return name;
        return name.substring(0, 1).toLowerCase() + name.substring(1);
    }

    private Map<String, Object> buildModel(ConfigModel.ApplicationGenerator cfg) {
        Map<String, Object> m = new HashMap<>();
        m.put("projectName", cfg.project.name);
        m.put("package", cfg.project.rootPackage);
        m.put("packagePath", packagePath(cfg.project.rootPackage));
        m.put("servicePackage", cfg.project.servicePackageName != null ? 
            cfg.project.rootPackage + "." + cfg.project.servicePackageName : cfg.project.rootPackage + ".service");
        m.put("controllerPackage", cfg.project.controllerPackageName != null ? 
            cfg.project.rootPackage + "." + cfg.project.controllerPackageName : cfg.project.rootPackage + ".controller");
        m.put("repositoryPackage", cfg.project.repositoryPackageName != null ? 
            cfg.project.rootPackage + "." + cfg.project.repositoryPackageName : cfg.project.rootPackage + ".repository");
        m.put("javaVersion", cfg.project.javaVersion != null ? cfg.project.javaVersion : 21);
        
        Map<String, Object> spring = new HashMap<>();
        Map<String, Object> boot = new HashMap<>();
        boot.put("version", cfg.project.springBootVersion != null ? cfg.project.springBootVersion : "3.5.0");
        spring.put("boot", boot);
        m.put("spring", spring);
        
        m.put("features", cfg.features);
        m.put("components", cfg.components);
        m.put("domain", cfg.domain);
        return m;
    }

    private String packagePath(String pkg) {
        return pkg == null ? "" : pkg.replace('.', '/');
    }
}
