package io.appgenerator.template;

import java.util.List;

public class TemplateMetadata {
    public String id;
    public String description;
    public List<String> files; // list of template files (relative paths under templates/<id>/templates)
}

