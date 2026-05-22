package com.modelgen.controller;

import com.modelgen.model.GeneratorResponse;
import com.modelgen.service.ModelGeneratorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ModelGeneratorController {

    private final ModelGeneratorService service;

    public ModelGeneratorController(ModelGeneratorService service) {
        this.service = service;
    }

    @GetMapping("/generate")
    public ResponseEntity<GeneratorResponse> generate(@RequestParam String url) {
        if (url == null || url.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(GeneratorResponse.ofError("El parámetro 'url' es obligatorio."));
        }

        GeneratorResponse response = service.generate(url);

        if (response.getError() != null) {
            return ResponseEntity.unprocessableEntity().body(response);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/generate/download")
    public ResponseEntity<byte[]> download(@RequestParam String url) {
        if (url == null || url.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        GeneratorResponse response = service.generate(url);
        if (response.getError() != null) {
            return ResponseEntity.unprocessableEntity().build();
        }

        try {
            byte[] zipBytes = buildZip(response.getClasses());
            String fileName = response.getRootClass() + "-models.zip";

            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=\"" + fileName + "\"")
                    .header("Content-Type", "application/zip")
                    .body(zipBytes);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    private byte[] buildZip(Map<String, String> sources) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (ZipOutputStream zos = new ZipOutputStream(baos, StandardCharsets.UTF_8)) {
            for (Map.Entry<String, String> entry : sources.entrySet()) {
                String className = entry.getKey();
                String source = entry.getValue();

                ZipEntry zipEntry = new ZipEntry(className + ".java");
                zos.putNextEntry(zipEntry);
                zos.write(source.getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }
        }

        return baos.toByteArray();
    }
}
