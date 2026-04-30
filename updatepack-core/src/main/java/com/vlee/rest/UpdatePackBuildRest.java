package com.vlee.rest;

import com.vlee.build.AsyncBuildService;
import com.vlee.common.R;
import com.vlee.constant.UpdatePackConstants;
import com.vlee.dto.request.CreatePackageRequest;
import com.vlee.dto.response.PackageVO;
import com.vlee.entity.UpdatePackage;
import com.vlee.service.UpdatePackProjectService;
import com.vlee.service.UpdatePackageService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/build")
public class UpdatePackBuildRest {

    private static final Logger log = LoggerFactory.getLogger(UpdatePackBuildRest.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Autowired
    private UpdatePackageService updatePackageService;
    @Autowired
    private UpdatePackProjectService projectService;
    @Autowired
    private AsyncBuildService asyncBuildService;

    @PostMapping
    public R createPackage(@RequestBody CreatePackageRequest req) {
        if (!StringUtils.hasText(req.getPackageName())) return R.fail("请输入更新包名称");
        if (req.getSelectedFiles() == null || req.getSelectedFiles().isEmpty()) return R.fail("请至少选择一个文件");

        UpdatePackage record = new UpdatePackage();
        record.setRowguid(UUID.randomUUID().toString());
        record.setPackageName(req.getPackageName());
        record.setDescription(req.getDescription());
        try {
            record.setProjects(MAPPER.writeValueAsString(
                    Collections.singletonList(new ArrayList<>(req.getSelectedFiles().keySet()))));
            record.setSelectedFiles(MAPPER.writeValueAsString(req.getSelectedFiles()));
        } catch (JsonProcessingException e) {
            return R.fail("参数序列化失败");
        }
        record.setProjectRoot(req.getProjectRoot());
        record.setProjectId(req.getProjectId());
        record.setStatus(UpdatePackConstants.STATUS_PACKING);
        record.setCreateTime(LocalDateTime.now());
        record.setOperatedate(LocalDateTime.now());
        record.setOperateuserguid("system");
        record.setOperateusername("系统管理员");
        updatePackageService.save(record);

        asyncBuildService.executeAsync(record, req.getSelectedFiles(), req.getProjectRoot(), false);

        PackageVO vo = new PackageVO();
        vo.setRowguid(record.getRowguid());
        vo.setStatus(record.getStatus());
        vo.setPackageName(record.getPackageName());
        return R.ok(vo);
    }

    @PostMapping("/{rowguid}/retry")
    public R retryPackage(@PathVariable String rowguid) {
        try {
            if (!StringUtils.hasText(rowguid)) return R.fail("缺少rowguid");

            UpdatePackage record = updatePackageService.getById(rowguid);
            if (record == null) return R.fail("记录不存在");
            if (!UpdatePackConstants.STATUS_FAILED.equals(record.getStatus())) return R.fail("只能重新打包失败的记录");

            String selectedFilesJson = record.getSelectedFiles();
            if (!StringUtils.hasText(selectedFilesJson)) return R.fail("缺少文件清单，无法重新打包");

            // 删除旧的 ZIP 文件
            if (StringUtils.hasText(record.getZipFileName())) {
                String oldOutputDir = projectService.getEffectiveOutputDir(record.getProjectId());
                File oldFile = new File(oldOutputDir + "/" + record.getZipFileName());
                if (oldFile.exists()) oldFile.delete();
            }

            record.setStatus(UpdatePackConstants.STATUS_PACKING);
            record.setOperatedate(LocalDateTime.now());
            record.setOperateuserguid("system");
            record.setOperateusername("系统管理员");
            record.setZipFileName(null);
            record.setFileSize(null);
            record.setPackOutput(null);
            updatePackageService.updateById(record);

            Map<String, List<String>> selectedFiles = MAPPER.readValue(selectedFilesJson,
                    new TypeReference<Map<String, List<String>>>() {
                    });

            asyncBuildService.executeAsync(record, selectedFiles, record.getProjectRoot(), true);

            PackageVO vo = new PackageVO();
            vo.setRowguid(record.getRowguid());
            vo.setStatus(record.getStatus());
            return R.ok(vo);
        } catch (Exception e) {
            log.error("重新打包失败", e);
            return R.fail("重新打包异常:" + e.getMessage());
        }
    }
}
