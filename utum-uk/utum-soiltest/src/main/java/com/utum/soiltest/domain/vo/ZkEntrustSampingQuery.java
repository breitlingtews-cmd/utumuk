package com.utum.soiltest.domain.vo;

import com.utum.soiltest.domain.ZkEntrustSamping;

/**
 * @author : huangboran
 * @date : 2024-12-17-11:10
 * @description : TODO
 **/
public class ZkEntrustSampingQuery extends ZkEntrustSamping {
    private String projectId;

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
}
