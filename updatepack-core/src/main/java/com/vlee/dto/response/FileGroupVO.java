package com.vlee.dto.response;

import java.util.List;

public class FileGroupVO {
    private String type;
    private String label;
    private List<FileItemVO> files;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public List<FileItemVO> getFiles() {
        return files;
    }

    public void setFiles(List<FileItemVO> files) {
        this.files = files;
    }
}
