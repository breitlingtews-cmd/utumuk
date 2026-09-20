package com.utum.device.domain.bo;

import com.utum.common.annotation.Excel;
import com.utum.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 钻机对象 uk_drilling_rig
 * 
 * @author huangboran
 * @date 2024-04-26
 */
public class UkDrillingRigBo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键id */
    private String id;


    /** 所属项目 */
    @NotNull(message = "所属项目Id不能为空")
    private String belongProjectId;

    /** 钻机班组 */
    @NotNull(message = "钻机班组不能为空")
    private String belongDrillingGroupId;

    /** 钻机编号 */
    @Size(max = 60,message = "钻机编号长度不能超过60个字符")
    private String drillingRigCode;

    /** 设备类型 */
    @Size(max = 60,message = "设备类型长度不能超过60个字符")
    private String drillingRigType;

    /** 设备型号 */
    @Size(max = 60,message = "设备型号长度不能超过60个字符")
    private String drillingRigModel;

    /** 机台高 */
    private Double drillingRigHeight;


    /** 机长 */
    @Size(max =  60,message = "机长长度不能超过60个字符")
    private String drillingRigCaptain;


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

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBelongProjectId() {
        return belongProjectId;
    }

    public void setBelongProjectId(String belongProjectId) {
        this.belongProjectId = belongProjectId;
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
