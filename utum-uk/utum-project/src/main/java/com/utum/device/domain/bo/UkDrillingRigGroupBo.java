package com.utum.device.domain.bo;

import com.utum.common.annotation.Excel;
import com.utum.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 钻机班组对象 更新插入修改 uk_drilling_rig_group
 * 
 * @author huangboran
 * @date 2024-04-26
 */
public class UkDrillingRigGroupBo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 钻机班组id */
    private String id;

    /** 所属项目 */
    @NotNull(message = "所属项目Id不能为空")
    private String belongProjectId;

    /** 班组名称 */
    @Size(max = 128,message = "班组名称长度不能超过128个字符")
    private String teamName;

    /** 班组队长 */
    @Size(max = 64,message = "班组队长长度不能超过64个字符")
    private String captain;

    /** 班组人员数量 */
    @Size(max = 32,message = "班组人员数量长度不能超过32个字符")
    private String headcount;

    /** 班组描述 */
    @Size(max = 255,message = "班组描述长度不能超过255个字符")
    private String description;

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
