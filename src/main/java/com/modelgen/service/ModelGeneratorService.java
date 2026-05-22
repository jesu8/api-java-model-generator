package com.modelgen.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.modelgen.service.analyzer.FieldDef;
import com.modelgen.service.analyzer.JsonModelAnalyzer;
import com.modelgen.service.fetcher.JsonFetcher;
import com.modelgen.service.generator.JavaClassRenderer;
import com.modelgen.model.GeneratorResponse;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.modelgen.utils.NameUtils.inferRootName;

@Service
public class ModelGeneratorService {

    private final ObjectMapper objectMapper;
    private final JsonFetcher jsonFetcher;
    private final JsonModelAnalyzer jsonModelAnalyzer;
    private final JavaClassRenderer javaClassRenderer;

    public ModelGeneratorService(ObjectMapper objectMapper,
                                 JsonFetcher jsonFetcher,
                                 JsonModelAnalyzer jsonModelAnalyzer,
                                 JavaClassRenderer javaClassRenderer) {
        this.objectMapper = objectMapper;
        this.jsonFetcher = jsonFetcher;
        this.jsonModelAnalyzer = jsonModelAnalyzer;
        this.javaClassRenderer = javaClassRenderer;
    }

    public GeneratorResponse generate(String url) {
        try {
            JsonNode root = objectMapper.readTree(jsonFetcher.fetch(url));

            String rootName = inferRootName(url);
            Map<String, List<FieldDef>> classMap = jsonModelAnalyzer.analyze(root, rootName);

            Map<String, String> sources = new LinkedHashMap<>();
            classMap.forEach((name, fields) -> sources.put(name, javaClassRenderer.render(name, fields)));

            return new GeneratorResponse(rootName, sources);
        } catch (IOException | InterruptedException e) {
            return GeneratorResponse.ofError("No se pudo obtener el JSON: " + e.getMessage());
        } catch (Exception e) {
            return GeneratorResponse.ofError("Error al analizar el JSON: " + e.getMessage());
        }
    }
}