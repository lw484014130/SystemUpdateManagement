package com.vlee.dto.response;

import java.util.List;

public class ProjectFilesVO {
    private String projectId;
    private String mavenName;
    private List<FileGroupVO> groups;
    private int totalFiles;

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getMavenName() {
        return mavenName;
    }

    public void setMavenName(String mavenName) {
        this.mavenName = mavenName;
    }

    public List<FileGroupVO> getGroups() {
        return groups;
    }

    public void setGroups(List<FileGroupVO> groups) {
        this.groups = groups;
    }

    public int getTotalFiles() {
        return totalFiles;
    }

    public void setTotalFiles(int totalFiles) {
        this.totalFiles = totalFiles;
    }
}
