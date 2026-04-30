package com.vlee.dto.request;

import java.util.List;

public class GetProjectFilesRequest {
    private String projectRoot;
    private List<String> projects;

    public String getProjectRoot() {
        return projectRoot;
    }

    public void setProjectRoot(String projectRoot) {
        this.projectRoot = projectRoot;
    }

    public List<String> getProjects() {
        return projects;
    }

    public void setProjects(List<String> projects) {
        this.projects = projects;
    }
}
