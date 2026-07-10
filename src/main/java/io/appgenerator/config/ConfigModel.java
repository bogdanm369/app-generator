package io.appgenerator.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;

public final class ConfigModel {

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JacksonXmlRootElement(localName = "applicationGenerator", namespace = "http://appgenerator.io/config/1.0")
    public static class ApplicationGenerator {
        public Project project;

        @JacksonXmlElementWrapper(localName = "options")
        @JacksonXmlProperty(localName = "option")
        public List<Option> options;

        @JacksonXmlElementWrapper(localName = "features")
        @JacksonXmlProperty(localName = "feature")
        public List<Feature> features;

        @JacksonXmlElementWrapper(localName = "components")
        @JacksonXmlProperty(localName = "component")
        public List<Component> components;

        public Domain domain;
    }

    public static class Project {
        public String name;
        public String type;
        public String architecture;
        public String template;
        public String language;
        public String buildTool;
        public Integer javaVersion;
        public String springBootVersion;
        public String rootPackage;
        public String servicePackageName;
        public String controllerPackageName;
        public String repositoryPackageName;
    }

    public static class Option {
        @JacksonXmlProperty(isAttribute = true)
        public String name;
    }

    public static class Feature {
        @JacksonXmlProperty(isAttribute = true)
        public String name;
    }

    public static class Component {
        @JacksonXmlProperty(isAttribute = true)
        public String name;

        @JacksonXmlProperty(isAttribute = true)
        public String type;

        @JacksonXmlProperty(isAttribute = true)
        public String packageName;

        @JacksonXmlProperty(isAttribute = true)
        public String ref;
    }

    public static class Domain {
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "resource")
        public List<Resource> resources;
    }

    public static class Resource {
        @JacksonXmlProperty(isAttribute = true)
        public String name;

        public Fields fields;
    }

    public static class Fields {
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "field")
        public List<Field> field;
    }

    public static class Field {
        @JacksonXmlProperty(isAttribute = true)
        public String name;

        @JacksonXmlProperty(isAttribute = true)
        public String type;

        @JacksonXmlProperty(isAttribute = true)
        public Boolean required;
    }
}
