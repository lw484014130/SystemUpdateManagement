package com.vlee.build;

import com.vlee.constant.UpdatePackConstants;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

@Component
public class WebappFileCollector implements FileCollector {

    @Override
    public boolean supports(String relativePath) {
        return relativePath.contains(UpdatePackConstants.SRC_WEBAPP);
    }

    @Override
    public int collect(File mavenPath, File moduleOutput, String relativePath, StringBuilder log) throws IOException {
        String webRel = relativePath.replace(UpdatePackConstants.SRC_WEBAPP, "");
        File targetFile = new File(moduleOutput, webRel);
        Files.createDirectories(targetFile.getParentFile().toPath());
        Files.copy(new File(mavenPath, relativePath).toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        log.append("  ").append(webRel).append(" (页面)\n");
        return 1;
    }
}
