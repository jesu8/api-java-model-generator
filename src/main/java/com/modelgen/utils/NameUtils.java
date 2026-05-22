package com.modelgen.utils;

import java.net.URI;
import java.util.Arrays;
import java.util.stream.Collectors;

public class NameUtils {

    public static String toPascalCase(String input) {
        return Arrays.stream(input.split("[_\\-\\s]+"))
                .filter(part -> !part.isEmpty())
                .map(part -> Character.toUpperCase(part.charAt(0)) + part.substring(1))
                .collect(Collectors.joining())
                .replaceAll("[^a-zA-Z0-9]", "");
    }

    public static String toCamelCase(String input) {
        String pascal = toPascalCase(input);
        return pascal.isEmpty() ? input : Character.toLowerCase(pascal.charAt(0)) + pascal.substring(1);
    }

    public static String capitalize(String s) {
        return (s == null || s.isEmpty()) ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public static String inferRootName(String url) {
        try {
            String[] parts = Arrays.stream(URI.create(url).getPath().split("/"))
                    .filter(p -> !p.isBlank())
                    .toArray(String[]::new);

            if (parts.length == 0) {
                return "Root";
            }

            String last = parts[parts.length - 1];
            if (last.matches("\\d+") && parts.length >= 2) {
                return toPascalCase(parts[parts.length - 2]) + "Detail";
            }

            return toPascalCase(last);
        } catch (Exception e) {
            return "Root";
        }
    }
}
