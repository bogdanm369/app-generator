package io.appgenerator.config;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfigLoaderTest {

    @Test
    public void loadExampleConfig() throws Exception {
        String xml = """
                <applicationGenerator xmlns="http://appgenerator.io/config/1.0">
                    <project>
                        <name>orders-service</name>
                        <type>microservice</type>
                        <architecture>mvc</architecture>
                        <template>spring-boot-rest</template>
                        <language>java</language>
                        <buildTool>maven</buildTool>
                        <javaVersion>21</javaVersion>
                        <springBootVersion>3.5.0</springBootVersion>
                        <rootPackage>com.abm.orders</rootPackage>
                    </project>
                </applicationGenerator>
                """;

        Path tmp = Files.createTempFile("gen-config", ".xml");
        Files.writeString(tmp, xml);

        ConfigLoader loader = new ConfigLoader();
        ConfigModel.ApplicationGenerator cfg = loader.load(tmp.toFile());

        assertThat(cfg).isNotNull();
        assertThat(cfg.project.name).isEqualTo("orders-service");
        assertThat(cfg.project.template).isEqualTo("spring-boot-rest");
        assertThat(cfg.project.rootPackage).isEqualTo("com.abm.orders");
    }
}

