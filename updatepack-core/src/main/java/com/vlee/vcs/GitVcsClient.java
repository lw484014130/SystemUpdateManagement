package com.vlee.vcs;

import com.vlee.common.ProcessExecutor;
import com.vlee.common.ExecResult;
import com.vlee.dto.ChangedFile;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.*;

@Component
public class GitVcsClient implements VcsClient {

    private final ProcessExecutor processExecutor;

    public GitVcsClient(ProcessExecutor processExecutor) {
        this.processExecutor = processExecutor;
    }

    @Override
    public boolean hasChanges(File repoDir, String relativePath) {
        ExecResult result = processExecutor.execute(repoDir, "git", "status", "--porcelain", "--", relativePath);
        return result.getOutput().trim().length() > 0;
    }

    @Override
    public String getLastCommitInfo(File repoDir, String relativePath) {
        ExecResult result = processExecutor.execute(repoDir, "git", "log", "-1", "--format=%s (%cr)", "--", relativePath);
        return result.getOutput().trim();
    }

    @Override
    public String getLastCommitTime(File repoDir, String relativePath) {
        ExecResult result = processExecutor.execute(repoDir, "git", "log", "-1", "--format=%ci", "--", relativePath);
        return result.getOutput().trim();
    }

    @Override
    public List<ChangedFile> getChangedFiles(File repoDir, String relativePath) throws Exception {
        Map<String, ChangedFile> fileMap = new LinkedHashMap<>();

        String commitTime = getLastCommitTime(repoDir, relativePath);

        // 已提交的变更：HEAD^ vs HEAD
        Set<String> committedFiles = new LinkedHashSet<>();
        collectDiffFiles(repoDir, relativePath, "HEAD^", "HEAD", committedFiles);
        for (String file : committedFiles) {
            fileMap.put(file, new ChangedFile(file, "committed", commitTime));
        }

        // 未提交的变更
        Set<String> uncommittedFiles = new LinkedHashSet<>();
        collectUncommittedFiles(repoDir, relativePath, uncommittedFiles);
        for (String file : uncommittedFiles) {
            fileMap.put(file, new ChangedFile(file, "uncommitted", ""));
        }

        return new ArrayList<>(fileMap.values());
    }

    private void collectDiffFiles(File repoDir, String mavenDir, String from, String to, Set<String> result) {
        ExecResult r = processExecutor.execute(repoDir,
                "git", "-c", "core.quotePath=false", "diff", "--name-status", from, to, "--", mavenDir + "/src/");
        for (String line : r.getOutput().split("\n")) {
            if (line.trim().isEmpty()) continue;
            char status = line.charAt(0);
            if (status == 'M' || status == 'A' || status == 'R') {
                String file = line.substring(1).trim();
                if (!file.isEmpty()) result.add(file);
            }
        }
    }

    private void collectUncommittedFiles(File repoDir, String mavenDir, Set<String> result) {
        ExecResult r = processExecutor.execute(repoDir,
                "git", "-c", "core.quotePath=false", "status", "--porcelain", "--", mavenDir + "/src/");
        for (String line : r.getOutput().split("\n")) {
            if (line.trim().length() < 4) continue;
            String xy = line.substring(0, 2);
            String filePart = line.substring(3).trim();
            if (filePart.contains(" -> ")) {
                filePart = filePart.substring(filePart.indexOf(" -> ") + 4);
            }
            char x = xy.charAt(0);
            char y = xy.charAt(1);
            if (x == 'M' || x == 'A' || x == 'R' || y == 'M' || y == 'A' || y == 'R') {
                if (!filePart.isEmpty()) result.add(filePart);
            }
        }
    }
}
