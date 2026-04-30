package com.vlee.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

@TableName("update_package")
public class UpdatePackage implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "rowguid", type = IdType.INPUT)
    private String rowguid;
    private String packageName;
    private String description;
    private String projects;
    private String selectedFiles;
    private String projectRoot;
    private String projectId;
    private String zipFileName;
    private Long fileSize;
    private String status;
    private String packOutput;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    private String operateuserguid;
    private String operateusername;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime operatedate;
    private Integer seqId;

    public String getRowguid() {
        return rowguid;
    }

    public void setRowguid(String rowguid) {
        this.rowguid = rowguid;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getProjects() {
        return projects;
    }

    public void setProjects(String projects) {
        this.projects = projects;
    }

    public String getSelectedFiles() {
        return selectedFiles;
    }

    public void setSelectedFiles(String selectedFiles) {
        this.selectedFiles = selectedFiles;
    }

    public String getProjectRoot() {
        return projectRoot;
    }

    public void setProjectRoot(String projectRoot) {
        this.projectRoot = projectRoot;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getZipFileName() {
        return zipFileName;
    }

    public void setZipFileName(String zipFileName) {
        this.zipFileName = zipFileName;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPackOutput() {
        return packOutput;
    }

    public void setPackOutput(String packOutput) {
        this.packOutput = packOutput;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getOperateuserguid() {
        return operateuserguid;
    }

    public void setOperateuserguid(String operateuserguid) {
        this.operateuserguid = operateuserguid;
    }

    public String getOperateusername() {
        return operateusername;
    }

    public void setOperateusername(String operateusername) {
        this.operateusername = operateusername;
    }

    public LocalDateTime getOperatedate() {
        return operatedate;
    }

    public void setOperatedate(LocalDateTime operatedate) {
        this.operatedate = operatedate;
    }

    public Integer getSeqId() {
        return seqId;
    }

    public void setSeqId(Integer seqId) {
        this.seqId = seqId;
    }
}
