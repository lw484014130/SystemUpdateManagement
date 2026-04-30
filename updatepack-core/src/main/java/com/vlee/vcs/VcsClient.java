package com.vlee.vcs;

import com.vlee.dto.ChangedFile;

import java.io.File;
import java.util.List;

public interface VcsClient {
    boolean hasChanges(File repoDir, String relativePath);

    String getLastCommitInfo(File repoDir, String relativePath);

    String getLastCommitTime(File repoDir, String relativePath);

    List<ChangedFile> getChangedFiles(File repoDir, String relativePath) throws Exception;
}
