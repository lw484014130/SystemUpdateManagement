package com.vlee.build;

import com.vlee.constant.UpdatePackConstants;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

@Component
public class ResourceFileCollector implements FileCollector {

    @Override
    public boolean supports(String relativePath) {
        return relativePath.contains(UpdatePackConstants.SRC_RESOURCES);
    }

    @Override
    public int collect(File mavenPath, File moduleOutput, String relativePath, StringBuilder log) throws IOException {
        String resRel = relativePath.replace(UpdatePackConstants.SRC_RESOURCES, "");
        File targetFile = new File(moduleOutput, UpdatePackConstants.WEB_INF_CLASSES + resRel);
        Files.createDirectories(targetFile.getParentFile().toPath());
        Files.copy(new File(mavenPath, relativePath).toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        log.append("  ").append(resRel).append(" (资源)\n");
        return 1;
    }
}
