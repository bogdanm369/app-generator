package io.appgenerator.template;

import io.appgenerator.exception.GeneratorException;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TemplateLoader {
    public TemplateMetadata load(String templateId) {
        String path = "/templates/" + templateId + "/template.yml";
        try (InputStream in = getClass().getResourceAsStream(path)) {
            if (in == null) throw new GeneratorException("Template metadata not found: " + path);
            try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                TemplateMetadata m = new TemplateMetadata();
                List<String> files = new ArrayList<>();
                String line;
                boolean inFiles = false;
                while ((line = r.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;
                    if (line.startsWith("id:")) {
                        m.id = line.substring(line.indexOf(':') + 1).trim();
                        continue;
                    }
                    if (line.startsWith("description:")) {
                        m.description = line.substring(line.indexOf(':') + 1).trim();
                        continue;
                    }
                    if (line.startsWith("files:")) {
                        inFiles = true;
                        continue;
                    }
                    if (inFiles) {
                        if (line.startsWith("-")) {
                            String v = line.substring(1).trim();
                            files.add(v);
                        } else {
                            // end of files section
                            inFiles = false;
                        }
                    }
                }
                m.files = files;
                return m;
            }
        } catch (Exception e) {
            throw new GeneratorException("Failed to load template metadata: " + e.getMessage(), e);
        }
    }
}

