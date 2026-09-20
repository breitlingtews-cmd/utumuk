package com.utum.device.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

import java.util.Date;

/**
 * 钻机对象 uk_drilling_rig
 * 
 * @author huangboran
 * @date 2024-04-26
 */
public class UkDrillingRig
{
    private static final long serialVersionUID = 1L;

    /** 主键id */
    private String id;

    /** 所属项目 */
    @Excel(name = "所属项目")
    private String belongProjectId;

    /** 钻机编号 */
    @Excel(name = "钻机编号")
    private String drillingRigCode;

    /** 设备类型 */
    @Excel(name = "设备类型")
    private String drillingRigType;

    /** 设备型号 */
    @Excel(name = "设备型号")
    private String drillingRigModel;

    /** 机台高 */
    @Excel(name = "机台高")
    private Double drillingRigHeight;

    /** 钻机班组 */
    @Excel(name = "钻机班组")
    private String belongDrillingGroupId;

    /** 机长 */
    @Excel(name = "机长")
    private String drillingRigCaptain;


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
    public void setDrillingRigCode(String drillingRigCode) 
    {
        this.drillingRigCode = drillingRigCode;
    }

    public String getDrillingRigCode() 
    {
        return drillingRigCode;
    }
    public void setDrillingRigType(String drillingRigType) 
    {
        this.drillingRigType = drillingRigType;
    }

    public String getDrillingRigType() 
    {
        return drillingRigType;
    }
    public void setDrillingRigModel(String drillingRigModel) 
    {
        this.drillingRigModel = drillingRigModel;
    }

    public String getDrillingRigModel() 
    {
        return drillingRigModel;
    }
    public void setDrillingRigHeight(Double drillingRigHeight)
    {
        this.drillingRigHeight = drillingRigHeight;
    }

    public Double getDrillingRigHeight()
    {
        return drillingRigHeight;
    }

    public String getBelongDrillingGroupId() {
        return belongDrillingGroupId;
    }

    public void setBelongDrillingGroupId(String belongDrillingGroupId) {
        this.belongDrillingGroupId = belongDrillingGroupId;
    }

    public void setDrillingRigCaptain(String drillingRigCaptain)
    {
        this.drillingRigCaptain = drillingRigCaptain;
    }

    public String getDrillingRigCaptain() 
    {
        return drillingRigCaptain;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("belongProjectId", getBelongProjectId())
            .append("drillingRigCode", getDrillingRigCode())
            .append("drillingRigType", getDrillingRigType())
            .append("drillingRigModel", getDrillingRigModel())
            .append("drillingRigHeight", getDrillingRigHeight())
            .append("belongDrillingGroupId", getBelongDrillingGroupId())
            .append("drillingRigCaptain", getDrillingRigCaptain())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
