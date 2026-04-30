package com.vlee.dto;

public class ChangedFile {
    private String path;
    private String fileStatus;
    private String commitTime;

    public ChangedFile() {
    }

    public ChangedFile(String path, String fileStatus, String commitTime) {
        this.path = path;
        this.fileStatus = fileStatus;
        this.commitTime = commitTime;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getFileStatus() {
        return fileStatus;
    }

    public void setFileStatus(String fileStatus) {
        this.fileStatus = fileStatus;
    }

    public String getCommitTime() {
        return commitTime;
    }

    public void setCommitTime(String commitTime) {
        this.commitTime = commitTime;
    }
}
