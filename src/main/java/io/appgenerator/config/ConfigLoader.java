package io.appgenerator.config;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import io.appgenerator.exception.GeneratorException;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class ConfigLoader {
    private final XmlMapper xmlMapper = new XmlMapper();
    private final Validator schemaValidator;

    public ConfigLoader() {
        this.schemaValidator = createSchemaValidator();
    }

    public ConfigModel.ApplicationGenerator load(File xmlFile) {
        try {
            validateXmlSchema(xmlFile);
            ConfigModel.ApplicationGenerator cfg = xmlMapper.readValue(xmlFile, ConfigModel.ApplicationGenerator.class);
            validate(cfg);
            return cfg;
        } catch (SAXException | IOException e) {
            throw new GeneratorException("Failed to read XML config: " + e.getMessage(), e);
        }
    }

    private Validator createSchemaValidator() {
        try {
            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            InputStream schemaStream = getClass().getResourceAsStream("/schemas/application-generator-1.0.xsd");
            if (schemaStream == null) {
                throw new GeneratorException("XSD schema not found in classpath");
            }
            Schema schema = schemaFactory.newSchema(new javax.xml.transform.stream.StreamSource(schemaStream));
            return schema.newValidator();
        } catch (SAXException e) {
            throw new GeneratorException("Failed to load XSD schema: " + e.getMessage(), e);
        }
    }

    private void validateXmlSchema(File xmlFile) throws SAXException, IOException {
        try {
            schemaValidator.validate(new javax.xml.transform.stream.StreamSource(xmlFile));
        } catch (SAXException e) {
            throw new GeneratorException("XML validation against schema failed: " + e.getMessage(), e);
        }
    }

    private void validate(ConfigModel.ApplicationGenerator cfg) {
        if (cfg == null) throw new GeneratorException("Config file is empty or malformed");
        if (cfg.project == null) throw new GeneratorException("Missing <project> section");
        if (cfg.project.name == null || cfg.project.name.isBlank()) throw new GeneratorException("Project name is required");
        if (cfg.project.template == null || cfg.project.template.isBlank()) throw new GeneratorException("Project template is required");
        
        String language = cfg.project.language == null ? "java" : cfg.project.language.toLowerCase();
        if (language.equals("java")) {
            if (cfg.project.rootPackage == null || cfg.project.rootPackage.isBlank()) 
                throw new GeneratorException("rootPackage is required for Java projects");
        }
    }
}

