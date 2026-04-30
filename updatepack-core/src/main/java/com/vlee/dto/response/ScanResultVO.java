package com.vlee.dto.response;

public class ScanResultVO {
    private String id;
    private String label;
    private String gitDir;
    private String mavenDir;
    private String mavenName;
    private String repoType;
    private boolean hasChanges;
    private String lastCommit;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getGitDir() {
        return gitDir;
    }

    public void setGitDir(String gitDir) {
        this.gitDir = gitDir;
    }

    public String getMavenDir() {
        return mavenDir;
    }

    public void setMavenDir(String mavenDir) {
        this.mavenDir = mavenDir;
    }

    public String getMavenName() {
        return mavenName;
    }

    public void setMavenName(String mavenName) {
        this.mavenName = mavenName;
    }

    public String getRepoType() {
        return repoType;
    }

    public void setRepoType(String repoType) {
        this.repoType = repoType;
    }

    public boolean isHasChanges() {
        return hasChanges;
    }

    public void setHasChanges(boolean hasChanges) {
        this.hasChanges = hasChanges;
    }

    public String getLastCommit() {
        return lastCommit;
    }

    public void setLastCommit(String lastCommit) {
        this.lastCommit = lastCommit;
    }
}
