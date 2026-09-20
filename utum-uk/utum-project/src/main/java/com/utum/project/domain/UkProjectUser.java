package com.utum.project.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

/**
 * 项目成员对象 uk_project_user
 * 
 * @author huangboran
 * @date 2024-04-24
 */
public class UkProjectUser extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 项目用户关系id */
    private String id;

    /** 项目成员id */
    @Excel(name = "项目成员id")
    private Long userId;

    /** 项目id */
    @Excel(name = "项目id")
    private String projectId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("userId", getUserId())
            .append("projectId", getProjectId())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
