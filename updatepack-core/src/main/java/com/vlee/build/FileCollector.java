package com.vlee.build;

import java.io.File;

public interface FileCollector {
    boolean supports(String relativePath);

    int collect(File mavenPath, File moduleOutput, String relativePath, StringBuilder log) throws Exception;
}
