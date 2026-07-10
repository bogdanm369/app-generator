package io.appgenerator.generator;

import io.appgenerator.config.ConfigModel;
import java.nio.file.Path;

public interface CodeGenerator {
    Path generate(Path outputRoot, ConfigModel.ApplicationGenerator config);
}
