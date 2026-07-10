package io.appgenerator.rendering;

import freemarker.cache.ClassTemplateLoader;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import io.appgenerator.exception.GeneratorException;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

public class TemplateRenderer {
    private final Configuration cfg;

    public TemplateRenderer() {
        cfg = new Configuration(Configuration.VERSION_2_3_31);
        cfg.setTemplateLoader(new ClassTemplateLoader(getClass(), "/templates/"));
        cfg.setDefaultEncoding("UTF-8");
    }

    /**
     * Render a template located under /templates/{templateId}/templates/{templatePath}
     */
    public String render(String templateId, String templatePath, Map<String, Object> model) {
        String resourcePath = "/" + templateId + "/templates/" + templatePath;
        try {
            Template t = cfg.getTemplate(resourcePath.substring(1)); // remove leading '/'
            try (StringWriter out = new StringWriter()) {
                t.process(model, out);
                return out.toString();
            }
        } catch (IOException | TemplateException e) {
            throw new GeneratorException("Failed to render template " + resourcePath + ": " + e.getMessage(), e);
        }
    }
}

