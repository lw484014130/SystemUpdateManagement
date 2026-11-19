package com.vlee.build;

import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Arrays;
import java.util.List;

@Component
public class FileCollectorChain {

    private final List<FileCollector> collectors;

    public FileCollectorChain(JavaFileCollector javaCollector,
                              ResourceFileCollector resourceCollector,
                              WebappFileCollector webappCollector) {
        this.collectors = Arrays.asList(javaCollector, resourceCollector, webappCollector);
    }

    public int dispatch(File mavenPath, File moduleOutput, String relativePath, StringBuilder log) throws Exception {
        if (new File(mavenPath, relativePath).isDirectory()) {
            return 0;
        }
        for (FileCollector collector : collectors) {
            if (collector.supports(relativePath)) {
                return collector.collect(mavenPath, moduleOutput, relativePath, log);
            }
        }
        return 0;
    }
}
