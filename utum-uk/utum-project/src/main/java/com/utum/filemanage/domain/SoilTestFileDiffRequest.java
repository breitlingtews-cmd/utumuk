package com.utum.filemanage.domain;

import java.util.List;

/**
 * 桌面端土工试验数据文件差异比对请求。
 */
public class SoilTestFileDiffRequest {

    private String projectId;

    private List<SoilTestFileSyncItem> files;

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public List<SoilTestFileSyncItem> getFiles() {
        return files;
    }

    public void setFiles(List<SoilTestFileSyncItem> files) {
        this.files = files;
    }
}
