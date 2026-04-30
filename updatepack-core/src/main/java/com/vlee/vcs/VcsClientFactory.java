package com.vlee.vcs;

import org.springframework.stereotype.Component;

import java.io.File;

@Component
public class VcsClientFactory {

    private final GitVcsClient gitClient;
    private final SvnVcsClient svnClient;

    public VcsClientFactory(GitVcsClient gitClient, SvnVcsClient svnClient) {
        this.gitClient = gitClient;
        this.svnClient = svnClient;
    }

    public VcsClient create(File repoDir) {
        if (new File(repoDir, ".svn").exists()) {
            return svnClient;
        }
        return gitClient;
    }
}
