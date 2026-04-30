package com.vlee.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vlee.entity.UpdatePackage;
import com.vlee.mapper.UpdatePackageMapper;
import org.springframework.stereotype.Service;

@Service
public class UpdatePackageService extends ServiceImpl<UpdatePackageMapper, UpdatePackage> {

    public Page<UpdatePackage> paginateByProject(int pageIndex, int pageSize, String projectId) {
        QueryWrapper<UpdatePackage> wrapper = new QueryWrapper<>();
        if (projectId != null && !projectId.isEmpty()) {
            wrapper.eq("project_id", projectId);
        }
        wrapper.orderByDesc("operatedate");
        return page(new Page<>(pageIndex + 1, pageSize), wrapper);
    }
}
