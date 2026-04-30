package com.vlee.rest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vlee.common.R;
import com.vlee.common.UpdatePackUtils;
import com.vlee.constant.UpdatePackConstants;
import com.vlee.dto.response.PackageVO;
import com.vlee.dto.response.ProjectFilesVO;
import com.vlee.entity.UpdatePackage;
import com.vlee.service.UpdatePackProjectService;
import com.vlee.service.UpdatePackageService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pack")
public class UpdatePackRest {

    private static final Logger log = LoggerFactory.getLogger(UpdatePackRest.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Autowired
    private UpdatePackageService updatePackageService;
    @Autowired
    private UpdatePackProjectService projectService;

    @GetMapping
    public R listPackages(@RequestParam(defaultValue = "0") int pageIndex,
                          @RequestParam(defaultValue = "10") int pageSize,
                          @RequestParam(required = false) String projectId) {
        try {
            if (pageIndex < 0) pageIndex = 0;
            if (pageSize < 1) pageSize = 10;

            Page<UpdatePackage> pageData = updatePackageService.paginateByProject(pageIndex, pageSize, projectId);
            List<PackageVO> rows = new ArrayList<>();
            for (UpdatePackage pkg : pageData.getRecords()) {
                rows.add(toPackageVO(pkg));
            }
            Map<String, Object> data = new java.util.LinkedHashMap<>();
            data.put("rows", rows);
            data.put("total", pageData.getTotal());
            return R.ok(data);
        } catch (Exception e) {
            log.error("查询更新包列表失败", e);
            return R.fail("查询失败:" + e.getMessage());
        }
    }

    @GetMapping("/{rowguid}")
    public R getPackageDetail(@PathVariable String rowguid) {
        try {
            if (!StringUtils.hasText(rowguid)) return R.fail("缺少rowguid");

            UpdatePackage pkg = updatePackageService.getById(rowguid);
            if (pkg == null) return R.fail("记录不存在");

            return R.ok(toPackageVO(pkg));
        } catch (Exception e) {
            log.error("查询更新包详情失败", e);
            return R.fail("查询失败:" + e.getMessage());
        }
    }

    @GetMapping("/{rowguid}/structure")
    public R getPackageStructure(@PathVariable String rowguid) {
        try {
            if (!StringUtils.hasText(rowguid)) return R.fail("缺少rowguid");

            UpdatePackage pkg = updatePackageService.getById(rowguid);
            if (pkg == null) return R.fail("记录不存在");

            String selectedFilesJson = pkg.getSelectedFiles();
            if (!StringUtils.hasText(selectedFilesJson)) return R.fail("无文件清单");

            Map<String, List<String>> selectedFiles = MAPPER.readValue(selectedFilesJson,
                    new TypeReference<Map<String, List<String>>>() {
                    });
            List<ProjectFilesVO> result = new ArrayList<>();
            for (Map.Entry<String, List<String>> entry : selectedFiles.entrySet()) {
                if (entry.getValue() == null || entry.getValue().isEmpty()) continue;
                String mavenDir = entry.getKey().substring(entry.getKey().indexOf('/') + 1);
                result.add(UpdatePackUtils.buildProjectFilesVO(
                        entry.getKey(), mavenDir, entry.getValue(), null, null));
            }
            return R.ok(result);
        } catch (Exception e) {
            log.error("获取更新包结构失败", e);
            return R.fail("查询失败:" + e.getMessage());
        }
    }

    @DeleteMapping("/{rowguid}")
    public R deletePackage(@PathVariable String rowguid) {
        try {
            if (!StringUtils.hasText(rowguid)) return R.fail("参数错误");

            UpdatePackage record = updatePackageService.getById(rowguid);
            if (record == null) return R.fail("记录不存在");

            if (StringUtils.hasText(record.getZipFileName())) {
                String outputDir = projectService.getEffectiveOutputDir(record.getProjectId());
                File zipFile = new File(outputDir + "/" + record.getZipFileName());
                if (zipFile.exists()) zipFile.delete();
            }
            updatePackageService.removeById(rowguid);
            return R.ok("删除成功", null);
        } catch (Exception e) {
            log.error("删除更新包失败", e);
            return R.fail("删除失败:" + e.getMessage());
        }
    }

    @GetMapping("/{rowguid}/download")
    public void downloadPackage(@PathVariable String rowguid, HttpServletResponse response) {
        try {
            UpdatePackage record = updatePackageService.getById(rowguid);
            if (record == null || !StringUtils.hasText(record.getZipFileName())) {
                response.sendError(404, "文件不存在");
                return;
            }
            String outputDir = projectService.getEffectiveOutputDir(record.getProjectId());
            File zipFile = new File(outputDir, record.getZipFileName());

            if (!zipFile.exists()) {
                response.sendError(404, "文件不存在: " + record.getZipFileName());
                return;
            }

            // 校验文件路径在输出目录内，防止路径遍历
            String canonicalOutput = new File(outputDir).getCanonicalPath();
            String canonicalFile = zipFile.getCanonicalPath();
            if (!canonicalFile.startsWith(canonicalOutput + File.separator)) {
                response.sendError(403, "非法文件路径");
                return;
            }

            response.setContentType("application/zip");
            String encodedName = java.net.URLEncoder.encode(record.getZipFileName(), "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedName);
            response.setContentLength((int) zipFile.length());
            try (InputStream is = new FileInputStream(zipFile);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[UpdatePackConstants.BUFFER_SIZE];
                int len;
                while ((len = is.read(buffer)) != -1) os.write(buffer, 0, len);
                os.flush();
            }
        } catch (Exception e) {
            log.error("下载更新包失败", e);
        }
    }

    private PackageVO toPackageVO(UpdatePackage pkg) {
        PackageVO vo = new PackageVO();
        vo.setRowguid(pkg.getRowguid());
        vo.setPackageName(pkg.getPackageName());
        vo.setDescription(pkg.getDescription());
        vo.setProjects(pkg.getProjects());
        vo.setProjectRoot(pkg.getProjectRoot());
        vo.setProjectId(pkg.getProjectId());
        vo.setZipFileName(pkg.getZipFileName());
        vo.setFileSize(pkg.getFileSize());
        vo.setStatus(pkg.getStatus());
        vo.setCreateTime(formatDate(pkg.getCreateTime()));
        vo.setOperateUserName(pkg.getOperateusername());
        return vo;
    }

    private String formatDate(LocalDateTime date) {
        if (date == null) return null;
        return date.format(DateTimeFormatter.ofPattern(UpdatePackConstants.DATE_FORMAT));
    }
}
