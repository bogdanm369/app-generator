package io.appgenerator.generator;

import io.appgenerator.config.ConfigModel;
import io.appgenerator.exception.GeneratorException;

public class GeneratorFactory {
    public static CodeGenerator create(ConfigModel.ApplicationGenerator cfg) {
        String language = cfg.project.language == null ? "java" : cfg.project.language.toLowerCase();
        String type = cfg.project.type == null ? "microservice" : cfg.project.type.toLowerCase();

        return switch (language) {
            case "java" -> new JavaCodeGenerator();
            case "typescript", "angular" -> new TypeScriptCodeGenerator();
            case "javascript", "react", "vue" -> new JavaScriptCodeGenerator();
            default -> throw new GeneratorException("Unsupported language: " + language);
        };
    }
}
