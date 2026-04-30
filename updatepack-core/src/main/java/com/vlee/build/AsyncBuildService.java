package com.vlee.build;

import com.vlee.entity.UpdatePackage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AsyncBuildService {

    private static final Logger log = LoggerFactory.getLogger(AsyncBuildService.class);

    private final BuildOrchestrator buildOrchestrator;

    public AsyncBuildService(BuildOrchestrator buildOrchestrator) {
        this.buildOrchestrator = buildOrchestrator;
    }

    @Async
    public void executeAsync(UpdatePackage record, Map<String, List<String>> selectedFiles,
                             String projectRoot, boolean isRetry) {
        try {
            buildOrchestrator.execute(record, selectedFiles, projectRoot, isRetry);
        } catch (Exception e) {
            log.error("{}打包异步执行异常", isRetry ? "重新" : "", e);
        }
    }
}
