package com.vlee.dto.request;

import java.util.List;
import java.util.Map;

public class CreatePackageRequest {
    private String packageName;
    private String description;
    private String projectRoot;
    private String projectId;
    private Map<String, List<String>> selectedFiles;

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getProjectRoot() {
        return projectRoot;
    }

    public void setProjectRoot(String projectRoot) {
        this.projectRoot = projectRoot;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public Map<String, List<String>> getSelectedFiles() {
        return selectedFiles;
    }

    public void setSelectedFiles(Map<String, List<String>> selectedFiles) {
        this.selectedFiles = selectedFiles;
    }
}
