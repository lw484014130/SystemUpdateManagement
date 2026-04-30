package com.vlee.rest;

import com.vlee.common.R;
import com.vlee.common.UpdatePackUtils;
import com.vlee.dto.ChangedFile;
import com.vlee.dto.request.GetProjectFilesRequest;
import com.vlee.dto.request.ScanProjectsRequest;
import com.vlee.dto.response.ProjectFilesVO;
import com.vlee.dto.response.ScanResultVO;
import com.vlee.vcs.VcsClient;
import com.vlee.vcs.VcsClientFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/scan")
public class UpdatePackScanRest {

    private static final Logger log = LoggerFactory.getLogger(UpdatePackScanRest.class);

    @Autowired
    private VcsClientFactory vcsClientFactory;

    @PostMapping
    public R scanProjects(@RequestBody ScanProjectsRequest req) {
        try {
            String rootDir = req.getRootDir();
            if (!StringUtils.hasText(rootDir)) return R.fail("请指定项目根目录");

            File root = new File(rootDir);
            if (!root.exists() || !root.isDirectory()) return R.fail("目录不存在: " + rootDir);

            // 校验路径合规性（防止路径遍历）
            root = root.getCanonicalFile();

            List<ScanResultVO> projects = new ArrayList<>();
            String effectiveRoot = rootDir;

            boolean isDirectRepo = new File(root, ".git").exists() || new File(root, ".svn").exists();

            if (isDirectRepo) {
                effectiveRoot = root.getParent();
                scanMavenModules(root, root.getName(), projects);
            } else {
                File[] subDirs = root.listFiles(File::isDirectory);
                if (subDirs != null) {
                    for (File subDir : subDirs) {
                        if (subDir.getName().startsWith(".") || "incremental-output".equals(subDir.getName())) continue;
                        if (new File(subDir, ".git").exists() || new File(subDir, ".svn").exists()) {
                            scanMavenModules(subDir, subDir.getName(), projects);
                        }
                    }
                }
            }

            java.util.Map<String, Object> data = new java.util.LinkedHashMap<>();
            data.put("data", projects);
            data.put("projectRoot", effectiveRoot);
            return R.ok(data);
        } catch (Exception e) {
            log.error("扫描 Maven 工程失败", e);
            return R.fail("扫描失败:" + e.getMessage());
        }
    }

    @PostMapping("/files")
    public R getProjectFiles(@RequestBody GetProjectFilesRequest req) {
        try {
            String projectRoot = req.getProjectRoot();
            List<String> projectIds = req.getProjects();

            List<ProjectFilesVO> files = new ArrayList<>();
            for (String projectId : projectIds) {
                String gitDirName = projectId.split("/")[0];
                String mavenDir = projectId.substring(gitDirName.length() + 1);

                File gitDir = new File(projectRoot, gitDirName);
                if (!gitDir.exists()) continue;

                VcsClient vcs = vcsClientFactory.create(gitDir);
                List<ChangedFile> allChanges = vcs.getChangedFiles(gitDir, mavenDir);
                files.add(UpdatePackUtils.buildProjectFilesVO(projectId, mavenDir, allChanges));
            }

            java.util.Map<String, Object> data = new java.util.LinkedHashMap<>();
            data.put("data", files);
            return R.ok(data);
        } catch (Exception e) {
            log.error("获取工程文件失败", e);
            return R.fail("获取失败:" + e.getMessage());
        }
    }

    private void scanMavenModules(File repoDir, String repoName, List<ScanResultVO> projects) {
        VcsClient vcs = vcsClientFactory.create(repoDir);
        List<File> pomFiles = UpdatePackUtils.findPomFiles(repoDir, 3);
        for (File pomFile : pomFiles) {
            String mavenRelPath = UpdatePackUtils.relativize(repoDir, pomFile.getParentFile());
            String mavenName = pomFile.getParentFile().getName();
            if (mavenRelPath.contains("META-INF")) continue;

            ScanResultVO vo = new ScanResultVO();
            vo.setId(repoName + "/" + mavenRelPath);
            vo.setLabel(repoName + " / " + mavenName);
            vo.setGitDir(repoName);
            vo.setMavenDir(mavenRelPath);
            vo.setMavenName(mavenName);
            vo.setRepoType(new File(repoDir, ".svn").exists() ? "svn" : "git");
            vo.setHasChanges(vcs.hasChanges(repoDir, mavenRelPath));
            vo.setLastCommit(vcs.getLastCommitInfo(repoDir, mavenRelPath));
            projects.add(vo);
        }
    }
}
