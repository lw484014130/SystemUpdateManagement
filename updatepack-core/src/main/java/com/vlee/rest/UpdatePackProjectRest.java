package com.vlee.rest;

import com.vlee.common.R;
import com.vlee.dto.request.SaveProjectRequest;
import com.vlee.dto.response.ProjectVO;
import com.vlee.entity.UpdatePackProject;
import com.vlee.service.UpdatePackProjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/project")
public class UpdatePackProjectRest {

    private static final Logger log = LoggerFactory.getLogger(UpdatePackProjectRest.class);

    @Autowired
    private UpdatePackProjectService projectService;

    @GetMapping
    public R list() {
        try {
            List<UpdatePackProject> projects = projectService.listAll();
            List<ProjectVO> rows = new ArrayList<>();
            for (UpdatePackProject p : projects) {
                rows.add(toVO(p));
            }
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("rows", rows);
            data.put("total", rows.size());
            return R.ok(data);
        } catch (Exception e) {
            log.error("获取项目列表失败", e);
            return R.fail("获取失败:" + e.getMessage());
        }
    }

    @PostMapping
    public R save(@RequestBody SaveProjectRequest req) {
        try {
            if (!StringUtils.hasText(req.getProjectName())) return R.fail("请输入项目名称");

            UpdatePackProject project;
            if (StringUtils.hasText(req.getProjectId())) {
                project = projectService.getById(req.getProjectId());
                if (project == null) return R.fail("项目不存在");
            } else {
                project = new UpdatePackProject();
                project.setProjectId(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
                project.setCreateTime(LocalDateTime.now());
                project.setIsDefault(0);
                project.setSortOrder(0);
            }

            project.setProjectName(req.getProjectName().trim());
            project.setProjectRoot(StringUtils.hasText(req.getProjectRoot()) ? req.getProjectRoot().trim() : null);
            project.setOutputDir(StringUtils.hasText(req.getOutputDir()) ? req.getOutputDir().trim() : null);
            project.setRepoType(StringUtils.hasText(req.getRepoType()) ? req.getRepoType().trim() : "git");

            if (StringUtils.hasText(req.getProjectId())) {
                projectService.updateById(project);
            } else {
                projectService.save(project);
            }
            return R.ok("保存成功", null);
        } catch (Exception e) {
            log.error("保存项目失败", e);
            return R.fail("保存失败:" + e.getMessage());
        }
    }

    @DeleteMapping("/{projectId}")
    public R delete(@PathVariable String projectId) {
        try {
            if (!StringUtils.hasText(projectId)) return R.fail("缺少项目ID");

            UpdatePackProject project = projectService.getById(projectId);
            if (project == null) return R.fail("项目不存在");
            if (project.getIsDefault() != null && project.getIsDefault() == 1) return R.fail("不能删除默认项目");

            projectService.removeById(projectId);
            return R.ok("删除成功", null);
        } catch (Exception e) {
            log.error("删除项目失败", e);
            return R.fail("删除失败:" + e.getMessage());
        }
    }

    @PutMapping("/{projectId}/default")
    public R setDefault(@PathVariable String projectId) {
        try {
            if (!StringUtils.hasText(projectId)) return R.fail("缺少项目ID");

            UpdatePackProject project = projectService.getById(projectId);
            if (project == null) return R.fail("项目不存在");

            projectService.setDefault(projectId);
            return R.ok("设置成功", null);
        } catch (Exception e) {
            log.error("设置默认项目失败", e);
            return R.fail("设置失败:" + e.getMessage());
        }
    }

    private ProjectVO toVO(UpdatePackProject p) {
        ProjectVO vo = new ProjectVO();
        vo.setProjectId(p.getProjectId());
        vo.setProjectName(p.getProjectName());
        vo.setProjectRoot(p.getProjectRoot());
        vo.setOutputDir(p.getOutputDir());
        vo.setRepoType(p.getRepoType());
        vo.setIsDefault(p.getIsDefault());
        vo.setSortOrder(p.getSortOrder());
        vo.setCreateTime(p.getCreateTime());
        return vo;
    }
}
