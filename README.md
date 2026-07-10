# Application Generator

A flexible, template-driven code generator for creating backend and frontend applications.

## Features

- **Multi-language support**: Java, TypeScript, JavaScript
- **Multiple application types**: Microservices, Frontend applications, Standalone Java apps
- **Template-based generation**: Uses FreeMarker for flexible templating
- **XML-based configuration**: Easy to understand and maintain
- **Customizable package structure**: Configure root packages and sub-packages for services, controllers, repositories
- **Date-stamped output**: Generated projects organized with yyyyMMdd prefix

## Architecture

```
App Generator
    ↓
Config Loader (reads XML)
    ↓
GeneratorFactory (selects appropriate generator based on language)
    ↓
CodeGenerator (Java/TypeScript/JavaScript specific)
    ↓
TemplateLoader (loads template metadata)
    ↓
TemplateRenderer (renders templates with FreeMarker)
    ↓
ProjectWriter (writes files to output directory)
```

## Usage

```bash
java -jar app-generator-0.1.0.jar <config.xml> [output-dir]
```

**Example:**
```bash
java -jar app-generator.jar config/orders-service.xml target/
```
```bash
java -jar target/app-generator.jar src/main/resources/config-samples/orders-service.xml /output
```


## Configuration Example

```xml
<?xml version="1.0" encoding="UTF-8"?>
<applicationGenerator xmlns="http://appgenerator.io/config/1.0"
                      xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                      xsi:schemaLocation="http://appgenerator.io/config/1.0
                                          classpath:schemas/application-generator-1.0.xsd">
    <project>
        <name>orders-service</name>
        <type>microservice</type>
        <template>spring-boot-rest</template>
        <language>java</language>
        <buildTool>maven</buildTool>
        <javaVersion>21</javaVersion>
        <springBootVersion>3.5.0</springBootVersion>
        <rootPackage>com.abm.orders</rootPackage>
        <servicePackageName>service</servicePackageName>
        <controllerPackageName>controller</controllerPackageName>
        <repositoryPackageName>repository</repositoryPackageName>
    </project>

    <features>
        <feature name="web"/>
        <feature name="validation"/>
        <feature name="security"/>
        <feature name="postgres"/>
        <feature name="openapi"/>
    </features>

    <components>
        <component name="OrderController" type="controller"/>
        <component name="OrderService" type="service"/>
        <component name="Order" type="entity"/>
        <component name="OrderRepository" type="repository"/>
    </components>

    <domain>
        <resource name="Order">
            <fields>
                <field name="id" type="Long" required="true"/>
                <field name="orderNumber" type="String" required="true"/>
                <field name="totalAmount" type="BigDecimal"/>
                <field name="createdAt" type="LocalDateTime"/>
            </fields>
        </resource>
    </domain>
</applicationGenerator>
```

## XSD Schema Validation

All configuration files are validated against the XSD schema located at:
```
src/main/resources/schemas/application-generator-1.0.xsd
```

**Benefits:**
- **XML Validation**: Ensures configuration files conform to the expected structure
- **IDE Support**: Full XML editor support with autocomplete and validation in IntelliJ IDEA, VS Code, etc.
- **Documentation**: Schema provides inline documentation for each element and attribute
- **Error Detection**: Clear error messages when configuration is invalid

**Using the Schema in Your IDE:**
1. Reference the schema in your XML file (as shown above)
2. IDE will automatically validate your XML against the schema
3. Get autocomplete suggestions and validation warnings

**Sample Configurations:**
- `src/main/resources/config-samples/orders-service.xml` - Backend microservice
- `src/main/resources/config-samples/customer-portal-ng.xml` - Frontend Angular app
- `src/main/resources/config-samples/invalid-config.xml` - Example of invalid config

## Configuration Elements

### Project
- **name**: Application name (used in output directory)
- **type**: Application type (microservice, frontend, standalone)
- **template**: Template ID to use
- **language**: Programming language (java, typescript, javascript)
- **buildTool**: Build tool (maven for Java, npm for frontend)
- **javaVersion**: Java version (for Java projects)
- **springBootVersion**: Spring Boot version (for Spring projects)
- **rootPackage**: Root package name (e.g., com.abm.orders)
- **servicePackageName**: Sub-package for services (optional, defaults to "service")
- **controllerPackageName**: Sub-package for controllers (optional, defaults to "controller")
- **repositoryPackageName**: Sub-package for repositories (optional, defaults to "repository")

### Features
Optional features to include in the generated application (e.g., security, validation, postgres)

### Components
Components to generate (e.g., OrderController, OrderService, Order entity, OrderRepository)

### Domain
Domain model definition with resources and fields

## Output Directory Structure

```
target/
├── 20260711_orders-service/          (date_appname)
│   ├── pom.xml
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/abm/orders/
│   │       │       ├── Application.java
│   │       │       ├── controller/
│   │       │       ├── service/
│   │       │       ├── repository/
│   │       │       └── entity/
│   │       └── resources/
│   │           └── application.yml
│   └── README.md
```

## Available Templates

- **spring-boot-rest**: Spring Boot REST microservice template

## Extending

### Adding a New Template

1. Create template metadata at: `src/main/resources/templates/{template-id}/template.yml`
2. Create template files at: `src/main/resources/templates/{template-id}/templates/`
3. Use `PACKAGE_PATH` token for package directory substitution
4. Use FreeMarker syntax for dynamic content

### Adding Language Support

1. Create a new class implementing `CodeGenerator` interface
2. Register it in `GeneratorFactory`
3. Implement the `generate()` method

## Building

```bash
mvn clean package
```

## Requirements

- Java 21+
- Maven 3.9+

## Technologies

- **Jackson**: XML parsing
- **FreeMarker**: Template rendering
- **SLF4J**: Logging

## License

MIT
