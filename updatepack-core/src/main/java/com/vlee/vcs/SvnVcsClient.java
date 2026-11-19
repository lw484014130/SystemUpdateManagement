package com.vlee.vcs;

import com.vlee.common.ProcessExecutor;
import com.vlee.common.ExecResult;
import com.vlee.dto.ChangedFile;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.*;

@Component
public class SvnVcsClient implements VcsClient {

    private final ProcessExecutor processExecutor;

    public SvnVcsClient(ProcessExecutor processExecutor) {
        this.processExecutor = processExecutor;
    }

    @Override
    public boolean hasChanges(File repoDir, String relativePath) {
        ExecResult result = processExecutor.execute(repoDir, "svn", "status", "--", relativePath + "/src/");
        return result.getOutput().trim().length() > 0;
    }

    @Override
    public String getLastCommitInfo(File repoDir, String relativePath) {
        ExecResult result = processExecutor.execute(repoDir, "svn", "info", "--show-item", "revision", "--", relativePath);
        String rev = result.getOutput().trim();
        return rev.isEmpty() ? "" : "r" + rev;
    }

    @Override
    public String getLastCommitTime(File repoDir, String relativePath) {
        ExecResult result = processExecutor.execute(repoDir, "svn", "info", "--show-item", "last-changed-date", "--", relativePath);
        return result.getOutput().trim();
    }

    @Override
    public List<ChangedFile> getChangedFiles(File repoDir, String relativePath) throws Exception {
        Map<String, ChangedFile> fileMap = new LinkedHashMap<>();
        String commitTime = getLastCommitTime(repoDir, relativePath);

        ExecResult r = processExecutor.execute(repoDir, "svn", "status", "--", relativePath + "/src/");
        for (String line : r.getOutput().split("\n")) {
            if (line.trim().length() < 2) continue;
            char status = line.charAt(0);
            if (status == 'M' || status == 'A' || status == 'R' || status == 'D') {
                String file = line.substring(1).trim();
                if (file.isEmpty() || status == 'D' || new File(repoDir, file).isDirectory()) continue;
                fileMap.put(file, new ChangedFile(file, "committed", commitTime));
            }
        }

        return new ArrayList<>(fileMap.values());
    }
}
