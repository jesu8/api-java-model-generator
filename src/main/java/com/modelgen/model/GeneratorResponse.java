package com.modelgen.model;

import java.util.Map;

public class GeneratorResponse {

    private String rootClass;
    private Map<String, String> classes;
    private int totalClasses;
    private String error;

    public GeneratorResponse() {}

    public GeneratorResponse(String rootClass, Map<String, String> classes) {
        this.rootClass = rootClass;
        this.classes = classes;
        this.totalClasses = classes.size();
    }

    public static GeneratorResponse ofError(String error) {
        GeneratorResponse r = new GeneratorResponse();
        r.error = error;
        return r;
    }

    public String getRootClass() { return rootClass; }
    public void setRootClass(String rootClass) { this.rootClass = rootClass; }

    public Map<String, String> getClasses() { return classes; }
    public void setClasses(Map<String, String> classes) { this.classes = classes; }

    public int getTotalClasses() { return totalClasses; }
    public void setTotalClasses(int totalClasses) { this.totalClasses = totalClasses; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
