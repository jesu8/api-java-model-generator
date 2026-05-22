package com.modelgen.service.analyzer;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.modelgen.utils.NameUtils.toCamelCase;
import static com.modelgen.utils.NameUtils.toPascalCase;

@Component
public class JsonModelAnalyzer {

    public Map<String, List<FieldDef>> analyze(JsonNode root, String rootName) {
        Map<String, List<FieldDef>> classMap = new LinkedHashMap<>();
        analyzeNode(root, rootName, classMap);
        return classMap;
    }

    private void analyzeNode(JsonNode node, String className, Map<String, List<FieldDef>> classMap) {
        if (!node.isObject() || classMap.containsKey(className)) {
            return;
        }

        List<FieldDef> fields = new ArrayList<>();
        Iterator<Map.Entry<String, JsonNode>> iterator = node.fields();

        while (iterator.hasNext()) {
            Map.Entry<String, JsonNode> entry = iterator.next();
            String originalName = entry.getKey();
            JsonNode value = entry.getValue();

            String javaName = toCamelCase(originalName);
            String javaType = resolveType(originalName, value, classMap);

            fields.add(new FieldDef(originalName, javaName, javaType));
        }

        classMap.put(className, fields);
    }

    private String resolveType(String key, JsonNode node, Map<String, List<FieldDef>> classMap) {
        if (node.isNull()) return "Object";
        if (node.isBoolean()) return "Boolean";
        if (node.isInt() || node.isLong()) return "Integer";
        if (node.isDouble() || node.isFloat()) return "Double";
        if (node.isTextual()) return "String";

        if (node.isArray()) {
            Iterator<JsonNode> elements = node.elements();
            if (!elements.hasNext()) {
                return "List<Object>";
            }

            JsonNode first = elements.next();
            if (first.isObject()) {
                String innerName = toPascalCase(key) + "Item";
                analyzeNode(first, innerName, classMap);
                return "List<" + innerName + ">";
            }

            return "List<" + resolveType(key, first, classMap) + ">";
        }

        if (node.isObject()) {
            String innerName = toPascalCase(key);
            analyzeNode(node, innerName, classMap);
            return innerName;
        }

        return "Object";
    }
}

