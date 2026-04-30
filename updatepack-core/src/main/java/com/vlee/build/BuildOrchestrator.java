package com.vlee.build;

import com.vlee.constant.UpdatePackConstants;
import com.vlee.entity.UpdatePackage;
import com.vlee.service.UpdatePackageService;
import com.vlee.service.UpdatePackProjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Component
public class BuildOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(BuildOrchestrator.class);

    private final MavenCompiler mavenCompiler;
    private final FileCollectorChain collectorChain;
    private final PackageZipper zipper;
    private final ReadmeGenerator readmeGenerator;
    private final UpdatePackageService packageService;
    private final UpdatePackProjectService projectService;

    public BuildOrchestrator(MavenCompiler mavenCompiler,
                             FileCollectorChain collectorChain,
                             PackageZipper zipper,
                             ReadmeGenerator readmeGenerator,
                             UpdatePackageService packageService,
                             UpdatePackProjectService projectService) {
        this.mavenCompiler = mavenCompiler;
        this.collectorChain = collectorChain;
        this.zipper = zipper;
        this.readmeGenerator = readmeGenerator;
        this.packageService = packageService;
        this.projectService = projectService;
    }

    public void execute(UpdatePackage record, Map<String, List<String>> selectedFiles,
                        String projectRoot, boolean isRetry) {
        String projectId = record.getProjectId();
        String outputDir = projectService.getEffectiveOutputDir(projectId);
        new File(outputDir).mkdirs();

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern(UpdatePackConstants.TIMESTAMP_FORMAT));
        String zipFileName = record.getPackageName() + "_" + timestamp + ".zip";
        String zipPath = outputDir + "/" + zipFileName;

        StringBuilder outputLog = new StringBuilder();
        int totalFiles = 0;

        try {
            // Step 1: 编译所有模块
            for (String pid : selectedFiles.keySet()) {
                File mavenPath = resolveMavenPath(projectRoot, pid);
                if (!mavenCompiler.compile(mavenPath, outputLog, projectRoot)) {
                    failBuild(record, outputLog, mavenPath.getName() + " 编译失败");
                    return;
                }
            }

            // Step 2: 收集文件到临时目录
            File tempDir = new File(outputDir, ".tmp_" + timestamp);
            tempDir.mkdirs();

            try {
                String packageName = record.getPackageName();
                for (Map.Entry<String, List<String>> entry : selectedFiles.entrySet()) {
                    String pid = entry.getKey();
                    List<String> files = entry.getValue();
                    if (files == null || files.isEmpty()) continue;

                    String mavenDir = pid.substring(pid.indexOf('/') + 1);
                    String mavenName = new File(mavenDir).getName();
                    File mavenPath = resolveMavenPath(projectRoot, pid);
                    File moduleOutput = new File(tempDir, packageName + "/" + mavenName);

                    for (String file : files) {
                        String stripped = file;
                        if (file.startsWith(mavenDir + "/")) {
                            stripped = file.substring(mavenDir.length() + 1);
                        }
                        totalFiles += collectorChain.dispatch(mavenPath, moduleOutput, stripped, outputLog);
                    }
                }

                // Step 3: 生成更新说明
                File readme = new File(tempDir, packageName + "/" + UpdatePackConstants.README_FILE);
                readmeGenerator.generate(readme, packageName, record.getDescription(),
                        selectedFiles.keySet(), totalFiles, isRetry);

                // Step 4: 打包为 ZIP
                zipper.zip(new File(tempDir, packageName), new File(zipPath), packageName);

                // Step 5: 更新记录
                record.setStatus(UpdatePackConstants.STATUS_COMPLETED);
                record.setZipFileName(zipFileName);
                record.setFileSize(new File(zipPath).length());

            } finally {
                deleteDirectory(tempDir);
            }

            String logStr = truncateLog(outputLog.toString());
            record.setPackOutput(logStr);
            packageService.updateById(record);

            String action = isRetry ? "重新打包完成" : "打包完成";
            log.info("{}: {}", action, zipFileName);

        } catch (Exception e) {
            log.error((isRetry ? "重新" : "") + "打包失败", e);
            failBuild(record, outputLog, e.getMessage());
        }
    }

    private File resolveMavenPath(String projectRoot, String projectId) {
        String gitDirName = projectId.split("/")[0];
        String mavenDir = projectId.substring(gitDirName.length() + 1);
        return new File(projectRoot + "/" + gitDirName + "/" + mavenDir);
    }

    private void failBuild(UpdatePackage record, StringBuilder logStr, String errorMsg) {
        String log = truncateLog(logStr.toString() + "\n" + errorMsg);
        record.setStatus(UpdatePackConstants.STATUS_FAILED);
        record.setPackOutput(log);
        packageService.updateById(record);
    }

    private String truncateLog(String logStr) {
        if (logStr.length() > UpdatePackConstants.MAX_LOG_LENGTH) {
            return logStr.substring(logStr.length() - UpdatePackConstants.MAX_LOG_LENGTH);
        }
        return logStr;
    }

    private void deleteDirectory(File dir) {
        if (dir == null || !dir.exists()) return;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) deleteDirectory(f);
                else f.delete();
            }
        }
        dir.delete();
    }
}
