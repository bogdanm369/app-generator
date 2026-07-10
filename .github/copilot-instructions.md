# GitHub Copilot Instructions

This repository contains a Java-based Application Generator.

The goal is to generate complete Java/Spring Boot projects from declarative configuration files.

## Core principles

- Minimum output text, prioritize low token consumption / copilot cost
- Prefer clean, modular architecture.
- Keep generation logic generic.
- Keep app-specific behavior in templates and metadata.
- Avoid hardcoded project structures where configuration or templates can be used.
- Write production-quality Java code, not demos.
- Use clear names and small focused classes.
- Favor immutability where reasonable.
- Add validation before generation.
- Fail fast with useful error messages.

## Technology stack

- Java 21
- Spring Boot 3.x where needed
- Maven
- JUnit 5
- AssertJ
- Jackson XML for XML parsing
- Jakarta Validation where appropriate
- FreeMarker for template rendering
- SnakeYAML for template metadata
- SLF4J for logging

## Architecture

Use these main modules/packages:

- `config` — user configuration model, XML parsing, XML validation
- `template` — template metadata model and loading
- `dependency` — dependency resolution
- `context` — generation context building
- `rendering` — FreeMarker template rendering
- `writer` — file-system output writing
- `generator` — orchestration layer
- `cli` — command-line entry point
- `exception` — custom exceptions

The generation pipeline should be:

1. Read XML user config.
2. Validate XML.
3. Map XML to Java config model.
4. Load selected template metadata.
5. Validate config against template capabilities.
6. Resolve dependencies.
7. Build generation context.
8. Render files.
9. Write generated project to disk.
10. Optionally verify generated output.

## Design rules

- Do not put template-specific branching in the core generator.
- Do not generate files directly from business logic.
- Use template definitions to decide which files are generated.
- Use feature flags to add optional dependencies/files.
- Keep XML user config separate from YAML template metadata.
- XML describes what the user wants.
- YAML describes what a template supports.
- FreeMarker files describe actual generated source code.

## Testing rules

- Add unit tests for config parsing.
- Add unit tests for XML validation.
- Add unit tests for dependency resolution.
- Add unit tests for template metadata loading.
- Add integration tests that generate a small Spring Boot microservice.
- Tests should not depend on the developer machine path.
- Use temporary directories for generation tests.

## Code style

- Prefer constructor injection.
- Avoid static utility classes unless they are truly stateless helpers.
- Avoid large methods.
- Avoid magic strings; use constants or enums.
- Prefer records for simple immutable data carriers.
- Prefer enums for app types, build tools, feature names, and component types.
- Use meaningful exception types.

## Initial supported generator scope

Start with a Spring Boot REST microservice generator.

Support:

- Maven project generation
- Java 21
- Spring Boot application class
- `pom.xml`
- `application.yml`
- root package configuration
- controller package
- service package
- repository package
- entity package
- model package
- config package
- exception package
- optional features:
    - web
    - validation
    - actuator
    - security
    - postgres
    - openapi

## Do not implement yet unless explicitly requested

- GUI
- Gradle support
- Kotlin support
- multiple databases
- Docker generation
- Kubernetes manifests
- full authentication flows
- complex domain modeling