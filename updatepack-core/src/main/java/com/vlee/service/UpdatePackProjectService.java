package com.vlee.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vlee.entity.UpdatePackProject;
import com.vlee.mapper.UpdatePackProjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class UpdatePackProjectService extends ServiceImpl<UpdatePackProjectMapper, UpdatePackProject> {

    public List<UpdatePackProject> listAll() {
        return list(new QueryWrapper<UpdatePackProject>().orderByAsc("sort_order", "create_time"));
    }

    public UpdatePackProject getDefault() {
        return getOne(new QueryWrapper<UpdatePackProject>()
                .eq("is_default", 1)
                .last("LIMIT 1"));
    }

    public UpdatePackProject getById(String projectId) {
        if (!StringUtils.hasText(projectId)) return null;
        return getOne(new QueryWrapper<UpdatePackProject>()
                .eq("project_id", projectId));
    }

    public void setDefault(String projectId) {
        update(new UpdateWrapper<UpdatePackProject>().set("is_default", 0));
        update(new UpdateWrapper<UpdatePackProject>()
                .eq("project_id", projectId)
                .set("is_default", 1));
    }

    public String getEffectiveProjectRoot(String projectId) {
        if (StringUtils.hasText(projectId)) {
            UpdatePackProject proj = getById(projectId);
            if (proj != null && StringUtils.hasText(proj.getProjectRoot())) {
                return proj.getProjectRoot();
            }
        }
        UpdatePackProject def = getDefault();
        if (def != null && StringUtils.hasText(def.getProjectRoot())) {
            return def.getProjectRoot();
        }
        return "/usr/local/新点项目/虹口新大厅";
    }

    public String getEffectiveOutputDir(String projectId) {
        if (StringUtils.hasText(projectId)) {
            UpdatePackProject proj = getById(projectId);
            if (proj != null && StringUtils.hasText(proj.getOutputDir())) {
                return proj.getOutputDir();
            }
        }
        UpdatePackProject def = getDefault();
        if (def != null && StringUtils.hasText(def.getOutputDir())) {
            return def.getOutputDir();
        }
        return "/usr/local/新点项目/虹口新大厅/项目个性化/系统更新管理/packages";
    }
}
