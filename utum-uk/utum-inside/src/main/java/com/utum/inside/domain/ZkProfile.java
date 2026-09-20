package com.utum.inside.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

/**
 * 【请填写功能名称】对象 zk_profile
 * 
 * @author huangboran
 * @date 2024-08-22
 */
public class ZkProfile extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 剖面图的唯一标识符，32位UUID */
    private String id;

    /** 剖面图的名称 */
    @Excel(name = "剖面图的名称")
    private String profileName;

    /** 详细的剖面图数据，采用JSONB格式 */
    @Excel(name = "详细的剖面图数据，采用JSONB格式")
    private String profileData;

    /** 钻孔ID */
    @Excel(name = "钻孔ID")
    private String boreholeId;

    /** 所属项目的ID */
    @Excel(name = "所属项目的ID")
    private String projectId;

    public void setId(String id) 
    {
        this.id = id;
    }

    public String getId() 
    {
        return id;
    }
    public void setProfileName(String profileName) 
    {
        this.profileName = profileName;
    }

    public String getProfileName() 
    {
        return profileName;
    }
    public void setProfileData(String profileData) 
    {
        this.profileData = profileData;
    }

    public String getProfileData() 
    {
        return profileData;
    }
    public void setBoreholeId(String boreholeId) 
    {
        this.boreholeId = boreholeId;
    }

    public String getBoreholeId() 
    {
        return boreholeId;
    }
    public void setProjectId(String projectId) 
    {
        this.projectId = projectId;
    }

    public String getProjectId() 
    {
        return projectId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("profileName", getProfileName())
            .append("profileData", getProfileData())
            .append("boreholeId", getBoreholeId())
            .append("projectId", getProjectId())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
