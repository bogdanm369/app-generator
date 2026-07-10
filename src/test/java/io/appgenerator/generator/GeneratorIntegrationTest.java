package io.appgenerator.generator;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class GeneratorIntegrationTest {

    @Test
    public void generateSimpleProject() throws Exception {
        String xml = """
                <applicationGenerator xmlns="http://appgenerator.io/config/1.0">
                    <project>
                        <name>orders-service</name>
                        <type>microservice</type>
                        <template>spring-boot-rest</template>
                        <language>java</language>
                        <rootPackage>com.abm.orders</rootPackage>
                    </project>
                </applicationGenerator>
                """;

        Path tmpXml = Files.createTempFile("gen", ".xml");
        Files.writeString(tmpXml, xml);

        Path out = Files.createTempDirectory("gen-out");

        io.appgenerator.generator.ProjectGenerator gen = new io.appgenerator.generator.ProjectGenerator();
        Path projectRoot = gen.generate(out, tmpXml.toFile());

        assertThat(Files.exists(projectRoot)).isTrue();
        assertThat(Files.exists(projectRoot.resolve("pom.xml"))).isTrue();
        assertThat(Files.exists(projectRoot.resolve("src/main/resources/application.yml"))).isTrue();
        assertThat(Files.exists(projectRoot.resolve("src/main/java/com/abm/orders/Application.java"))).isTrue();
        assertThat(Files.exists(projectRoot.resolve("src/main/java/com/abm/orders/controller/HelloController.java"))).isTrue();
    }
}

