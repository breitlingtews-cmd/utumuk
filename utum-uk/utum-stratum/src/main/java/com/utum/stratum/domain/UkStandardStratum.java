package com.utum.stratum.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

import javax.validation.constraints.*;
import java.util.Date;

/**
 * 标准地层对象 uk_standard_stratum
 * 
 * @author huangboran
 * @date 2024-04-28
 */
public class UkStandardStratum
{
    private static final long serialVersionUID = 1L;

    /** 主键id */
    private String id;

    /** 所属项目id */
//    @Excel(name = "所属项目id")
    private String belongProjectId;

    /** 地层编号 */
    @Excel(name = "地层编号",cellType= Excel.ColumnType.STRING)
    @NotBlank(message = "地层编号不能为空")
    private String layerCode;

    /** 地层类型 */
    @Excel(name = "地层类型")
    @NotBlank(message = "地层类型不能为空")
    private String layerType;

    /** 地层名称 */
    @Excel(name = "地层名称")
    @NotBlank(message = "地层名称不能为空")
    private String layerName;

    /** 地层时代 */
    @Excel(name = "地层时代")
    private String layerAge;

    /** 地层成因 */
    @Excel(name = "地层成因")
    private String layerOrigin;

    /** 颜色 */
    @Excel(name = "颜色")
    private String layerColor;

    /** 状态 */
//    @Excel(name = "状态")
    private String layerState;

    /** 湿度 */
    @Excel(name = "湿度")
    private String layerHumidity;

    /** 密实度 */
    @Excel(name = "密实度")
    private String layerDensity;

    /** 可塑性 */
    @Excel(name = "可塑性")
    private String layerPlasticity;

    /** 风化程度 */
    @Excel(name = "风化程度")
    private String weatheringDegree;

    /** 完整程度 */
    @Excel(name = "完整程度")
    private String layerCompleteness;

    /** 坚硬程度 */
    @Excel(name = "坚硬程度")
    private String layerHardness;

    /** 地层描述 */
    @Excel(name = "地层描述")
    private String layerDescription;

    /** 柱状图颜色 */
//    @Excel(name = "柱状图颜色")
    private String histogramColor;

    /** 图片地址 */
//    @Excel(name = "图片地址")
    private String imageUrl;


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

    public void setLayerCode(String layerCode)
    {
        this.layerCode = layerCode;
    }

    public String getLayerCode() 
    {
        return layerCode;
    }
    public void setLayerType(String layerType) 
    {
        this.layerType = layerType;
    }

    public String getLayerType() 
    {
        return layerType;
    }
    public void setLayerName(String layerName) 
    {
        this.layerName = layerName;
    }

    public String getLayerName() 
    {
        return layerName;
    }
    public void setLayerAge(String layerAge) 
    {
        this.layerAge = layerAge;
    }

    public String getLayerAge() 
    {
        return layerAge;
    }
    public void setLayerOrigin(String layerOrigin) 
    {
        this.layerOrigin = layerOrigin;
    }

    public String getLayerOrigin() 
    {
        return layerOrigin;
    }
    public void setLayerColor(String layerColor) 
    {
        this.layerColor = layerColor;
    }

    public String getLayerColor() 
    {
        return layerColor;
    }
    public void setLayerState(String layerState) 
    {
        this.layerState = layerState;
    }

    public String getLayerState() 
    {
        return layerState;
    }
    public void setLayerHumidity(String layerHumidity) 
    {
        this.layerHumidity = layerHumidity;
    }

    public String getLayerHumidity() 
    {
        return layerHumidity;
    }
    public void setLayerDensity(String layerDensity) 
    {
        this.layerDensity = layerDensity;
    }

    public String getLayerDensity() 
    {
        return layerDensity;
    }
    public void setLayerPlasticity(String layerPlasticity) 
    {
        this.layerPlasticity = layerPlasticity;
    }

    public String getLayerPlasticity() 
    {
        return layerPlasticity;
    }
    public void setWeatheringDegree(String weatheringDegree) 
    {
        this.weatheringDegree = weatheringDegree;
    }

    public String getWeatheringDegree() 
    {
        return weatheringDegree;
    }
    public void setLayerCompleteness(String layerCompleteness) 
    {
        this.layerCompleteness = layerCompleteness;
    }

    public String getLayerCompleteness() 
    {
        return layerCompleteness;
    }
    public void setLayerHardness(String layerHardness) 
    {
        this.layerHardness = layerHardness;
    }

    public String getLayerHardness() 
    {
        return layerHardness;
    }
    public void setLayerDescription(String layerDescription) 
    {
        this.layerDescription = layerDescription;
    }

    public String getLayerDescription() 
    {
        return layerDescription;
    }
    public void setHistogramColor(String histogramColor) 
    {
        this.histogramColor = histogramColor;
    }

    public String getHistogramColor() 
    {
        return histogramColor;
    }
    public void setImageUrl(String imageUrl) 
    {
        this.imageUrl = imageUrl;
    }

    public String getImageUrl() 
    {
        return imageUrl;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("belongProjectId", getBelongProjectId())
            .append("layerCode", getLayerCode())
            .append("layerType", getLayerType())
            .append("layerName", getLayerName())
            .append("layerAge", getLayerAge())
            .append("layerOrigin", getLayerOrigin())
            .append("layerColor", getLayerColor())
            .append("layerState", getLayerState())
            .append("layerHumidity", getLayerHumidity())
            .append("layerDensity", getLayerDensity())
            .append("layerPlasticity", getLayerPlasticity())
            .append("weatheringDegree", getWeatheringDegree())
            .append("layerCompleteness", getLayerCompleteness())
            .append("layerHardness", getLayerHardness())
            .append("layerDescription", getLayerDescription())
            .append("histogramColor", getHistogramColor())
            .append("imageUrl", getImageUrl())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
