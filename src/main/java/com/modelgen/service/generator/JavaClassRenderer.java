package com.modelgen.service.generator;

import com.modelgen.service.analyzer.FieldDef;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.modelgen.utils.NameUtils.capitalize;

@Component
public class JavaClassRenderer {

    public String render(String className, List<FieldDef> fields) {
        StringBuilder sb = new StringBuilder();
        boolean needsList = fields.stream().anyMatch(field -> field.type().startsWith("List<"));

        sb.append("import com.fasterxml.jackson.annotation.JsonProperty;\n");
        if (needsList) {
            sb.append("import java.util.List;\n");
        }
        sb.append('\n');

        sb.append("public class ").append(className).append(" {\n\n");

        for (FieldDef field : fields) {
            if (!field.originalName().equals(field.javaName())) {
                sb.append("    @JsonProperty(\"").append(field.originalName()).append("\")\n");
            }
            sb.append("    private ").append(field.type()).append(" ").append(field.javaName()).append(";\n");
        }

        sb.append('\n');

        for (FieldDef field : fields) {
            String cap = capitalize(field.javaName());
            sb.append("    public ").append(field.type()).append(" get").append(cap)
                    .append("() { return ").append(field.javaName()).append("; }\n");
            sb.append("    public void set").append(cap).append("(").append(field.type())
                    .append(" ").append(field.javaName()).append(") { this.")
                    .append(field.javaName()).append(" = ").append(field.javaName()).append("; }\n\n");
        }

        sb.append("}\n");
        return sb.toString();
    }
}

