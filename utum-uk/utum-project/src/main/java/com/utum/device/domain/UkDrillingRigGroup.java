package com.utum.device.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

import java.util.Date;

/**
 * 钻机班组对象 uk_drilling_rig_group
 * 
 * @author huangboran
 * @date 2024-04-26
 */
public class UkDrillingRigGroup
{
    private static final long serialVersionUID = 1L;

    /** 钻机班组id */
    private String id;

    /** 所属项目 */
    @Excel(name = "所属项目")
    private String belongProjectId;

    /** 班组名称 */
    @Excel(name = "班组名称")
    private String teamName;

    /** 班组队长 */
    @Excel(name = "班组队长")
    private String captain;

    /** 班组人员数量 */
    @Excel(name = "班组人员数量")
    private String headcount;

    /** 班组描述 */
    @Excel(name = "班组描述")
    private String description;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getId()
    {
        return id;
    }
    public void setBelongProjectId(String belongProjectId)
    {
        this.belongProjectId = belongProjectId;
    }

    public String getBelongProjectId()
    {
        return belongProjectId;
    }
    public void setTeamName(String teamName) 
    {
        this.teamName = teamName;
    }

    public String getTeamName() 
    {
        return teamName;
    }
    public void setCaptain(String captain) 
    {
        this.captain = captain;
    }

    public String getCaptain() 
    {
        return captain;
    }
    public void setHeadcount(String headcount) 
    {
        this.headcount = headcount;
    }

    public String getHeadcount() 
    {
        return headcount;
    }
    public void setDescription(String description) 
    {
        this.description = description;
    }

    public String getDescription() 
    {
        return description;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("belongProjectId", getBelongProjectId())
            .append("teamName", getTeamName())
            .append("captain", getCaptain())
            .append("headcount", getHeadcount())
            .append("description", getDescription())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
