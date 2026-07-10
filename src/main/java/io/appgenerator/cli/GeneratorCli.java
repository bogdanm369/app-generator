package io.appgenerator.cli;

import io.appgenerator.exception.GeneratorException;
import io.appgenerator.generator.CodeGenerator;
import io.appgenerator.generator.GeneratorFactory;
import io.appgenerator.config.ConfigLoader;
import io.appgenerator.config.ConfigModel;

import java.nio.file.Path;

public class GeneratorCli {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar app-generator.jar <config.xml> [output-dir]");
            System.exit(2);
        }

        java.io.File xml = new java.io.File(args[0]);
        Path out = args.length > 1 ? Path.of(args[1]) : Path.of(System.getProperty("user.dir"), "target");

        ConfigLoader loader = new ConfigLoader();
        ConfigModel.ApplicationGenerator cfg = loader.load(xml);

        CodeGenerator gen = GeneratorFactory.create(cfg);
        try {
            Path projectRoot = gen.generate(out, cfg);
            System.out.println("✓ Generated project at: " + projectRoot.toAbsolutePath());
        } catch (GeneratorException e) {
            System.err.println("✗ Generation failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}

