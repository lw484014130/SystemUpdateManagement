package com.vlee.build;

import com.vlee.constant.UpdatePackConstants;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

@Component
public class JavaFileCollector implements FileCollector {

    @Override
    public boolean supports(String relativePath) {
        return relativePath.contains(UpdatePackConstants.SRC_JAVA);
    }

    @Override
    public int collect(File mavenPath, File moduleOutput, String relativePath, StringBuilder log) throws IOException {
        File classesDir = new File(mavenPath, UpdatePackConstants.TARGET_CLASSES);
        String classPath = relativePath.replace(UpdatePackConstants.SRC_JAVA, "").replaceAll("\\.java$", "");
        String classDir = classPath.substring(0, classPath.lastIndexOf('/'));
        String classBase = classPath.substring(classPath.lastIndexOf('/') + 1);

        File classDirFile = new File(classesDir, classDir);
        File[] classFiles = classDirFile.listFiles((dir, name) ->
                name.startsWith(classBase) && name.endsWith(UpdatePackConstants.EXT_CLASS));

        int count = 0;
        if (classFiles != null) {
            File targetDir = new File(moduleOutput, UpdatePackConstants.WEB_INF_CLASSES + classDir);
            Files.createDirectories(targetDir.toPath());
            for (File cf : classFiles) {
                Files.copy(cf.toPath(), new File(targetDir, cf.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
                log.append("  ").append(cf.getName()).append("\n");
                count++;
            }
        }
        return count;
    }
}
