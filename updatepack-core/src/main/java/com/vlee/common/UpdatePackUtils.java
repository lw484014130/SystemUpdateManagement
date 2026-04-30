package com.vlee.common;

import com.vlee.constant.UpdatePackConstants;
import com.vlee.dto.ChangedFile;
import com.vlee.dto.response.FileGroupVO;
import com.vlee.dto.response.FileItemVO;
import com.vlee.dto.response.ProjectFilesVO;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public final class UpdatePackUtils {

    private UpdatePackUtils() {
    }

    public static List<File> findPomFiles(File dir, int maxDepth) {
        List<File> result = new ArrayList<>();
        if (maxDepth <= 0 || dir == null || !dir.exists()) return result;
        File[] children = dir.listFiles();
        if (children == null) return result;
        for (File child : children) {
            if (child.isFile() && "pom.xml".equals(child.getName())) {
                result.add(child);
            } else if (child.isDirectory()) {
                String name = child.getName();
                if ("target".equals(name) || "META-INF".equals(name) ||
                        "node_modules".equals(name) || "dist".equals(name) || name.startsWith("."))
                    continue;
                result.addAll(findPomFiles(child, maxDepth - 1));
            }
        }
        return result;
    }

    public static String relativize(File base, File target) {
        return base.toPath().relativize(target.toPath()).toString().replace('\\', '/');
    }

    public static void addGroupIfNotEmpty(List<FileGroupVO> groups, String type, String label, List<FileItemVO> files) {
        if (!files.isEmpty()) {
            FileGroupVO g = new FileGroupVO();
            g.setType(type);
            g.setLabel(label);
            g.setFiles(files);
            groups.add(g);
        }
    }

    public static FileItemVO buildFileItem(String path, String mavenDir, String fileStatus, String commitTime) {
        String display = path;
        if (display.startsWith(mavenDir + "/")) {
            display = display.substring(mavenDir.length() + 1);
        }
        FileItemVO item = new FileItemVO();
        item.setPath(path);
        item.setName(display);
        item.setFileStatus(fileStatus);
        item.setCommitTime(commitTime);
        return item;
    }

    public static void categorizeAndGroup(String path, String mavenDir, String fileStatus, String commitTime,
                                          List<FileItemVO> javaFiles, List<FileItemVO> resourceFiles, List<FileItemVO> webappFiles) {
        FileItemVO item = buildFileItem(path, mavenDir, fileStatus, commitTime);
        if (path.contains(UpdatePackConstants.SRC_JAVA)) {
            javaFiles.add(item);
        } else if (path.contains(UpdatePackConstants.SRC_RESOURCES)) {
            resourceFiles.add(item);
        } else if (path.contains(UpdatePackConstants.SRC_WEBAPP)) {
            webappFiles.add(item);
        }
    }

    public static ProjectFilesVO buildProjectFilesVO(String projectId, String mavenDir, List<String> filePaths,
                                                     String fileStatus, String commitTime) {
        String mavenName = new File(mavenDir).getName();

        List<FileItemVO> javaFiles = new ArrayList<>();
        List<FileItemVO> resourceFiles = new ArrayList<>();
        List<FileItemVO> webappFiles = new ArrayList<>();

        for (String path : filePaths) {
            categorizeAndGroup(path, mavenDir, fileStatus, commitTime,
                    javaFiles, resourceFiles, webappFiles);
        }

        List<FileGroupVO> groups = new ArrayList<>();
        addGroupIfNotEmpty(groups, "java", "Java文件", javaFiles);
        addGroupIfNotEmpty(groups, "resources", "资源文件", resourceFiles);
        addGroupIfNotEmpty(groups, "webapp", "页面文件", webappFiles);

        ProjectFilesVO vo = new ProjectFilesVO();
        vo.setProjectId(projectId);
        vo.setMavenName(mavenName);
        vo.setGroups(groups);
        vo.setTotalFiles(filePaths.size());
        return vo;
    }

    public static ProjectFilesVO buildProjectFilesVO(String projectId, String mavenDir, List<ChangedFile> changedFiles) {
        String mavenName = new File(mavenDir).getName();

        List<FileItemVO> javaFiles = new ArrayList<>();
        List<FileItemVO> resourceFiles = new ArrayList<>();
        List<FileItemVO> webappFiles = new ArrayList<>();

        for (ChangedFile cf : changedFiles) {
            categorizeAndGroup(cf.getPath(), mavenDir, cf.getFileStatus(), cf.getCommitTime(),
                    javaFiles, resourceFiles, webappFiles);
        }

        List<FileGroupVO> groups = new ArrayList<>();
        addGroupIfNotEmpty(groups, "java", "Java文件", javaFiles);
        addGroupIfNotEmpty(groups, "resources", "资源文件", resourceFiles);
        addGroupIfNotEmpty(groups, "webapp", "页面文件", webappFiles);

        ProjectFilesVO vo = new ProjectFilesVO();
        vo.setProjectId(projectId);
        vo.setMavenName(mavenName);
        vo.setGroups(groups);
        vo.setTotalFiles(changedFiles.size());
        return vo;
    }
}
