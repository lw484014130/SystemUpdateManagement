package com.vlee.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SaveConfigRequest {
    @JsonProperty("maven_path")
    private String mavenPath;

    public String getMavenPath() {
        return mavenPath;
    }

    public void setMavenPath(String mavenPath) {
        this.mavenPath = mavenPath;
    }
}
