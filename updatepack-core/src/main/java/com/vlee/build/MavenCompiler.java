package com.vlee.build;

import com.vlee.common.ProcessExecutor;
import com.vlee.common.ExecResult;
import com.vlee.common.UpdatePackUtils;
import com.vlee.constant.UpdatePackConstants;
import com.vlee.service.UpdatePackConfigService;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

@Component
public class MavenCompiler {

    private final ProcessExecutor processExecutor;
    private final UpdatePackConfigService configService;

    public MavenCompiler(ProcessExecutor processExecutor, UpdatePackConfigService configService) {
        this.processExecutor = processExecutor;
        this.configService = configService;
    }

    public boolean compile(File mavenDir, StringBuilder log, String projectRoot) {
        String mvnCmd = configService.getMavenPath();
        log.append("编译 ").append(mavenDir.getName()).append(" ...\n");

        ExecResult result = processExecutor.execute(mavenDir, mvnCmd, "compile", "-q", "-U");
        if (result.isSuccess()) {
            log.append(mavenDir.getName()).append(" 编译完成\n");
            return true;
        }

        if (projectRoot != null && result.getOutput().contains("Could not resolve dependencies")) {
            log.append(result.getOutput());
            log.append("\n检测到依赖缺失，安装本地 Maven 模块...\n");
            installAllModules(projectRoot, mvnCmd, log);
            log.append("重试编译...\n");

            ExecResult retry = processExecutor.execute(mavenDir, mvnCmd, "compile", "-q");
            if (retry.isSuccess()) {
                log.append(mavenDir.getName()).append(" 编译完成\n");
                return true;
            }
            log.append(retry.getOutput());
            return false;
        }

        log.append(result.getOutput());
        return false;
    }

    private void installAllModules(String projectRoot, String mvnCmd, StringBuilder log) {
        List<File> allPoms = UpdatePackUtils.findPomFiles(new File(projectRoot), UpdatePackConstants.SCAN_DEPTH);
        for (File pom : allPoms) {
            File moduleDir = pom.getParentFile();
            log.append("安装 ").append(moduleDir.getName()).append("...\n");
            ExecResult r = processExecutor.execute(moduleDir, mvnCmd, "install", "-q", "-DskipTests");
            if (!r.isSuccess()) {
                log.append("警告: ").append(moduleDir.getName()).append(" 安装失败\n");
            }
        }
    }
}
