package com.utum.soiltest.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

import java.time.LocalDateTime;

/**
 * 【请填写功能名称】对象 zk_entrust_samping
 * 
 * @author huangboran
 * @date 2024-06-14
 */
public class ZkEntrustSamping extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 钻孔编号 */
    @Excel(name = "钻孔编号")
    private String zkCode;

    /** 样品编号 */
    @Excel(name = "样品编号")
    private String sampingCode;

    /** 样品深度 */
    @Excel(name = "样品深度")
    private String sampingDepth;

    /** 野外定名 */
    @Excel(name = "野外定名")
    private String sampingName;

    /** 地层编号 */
    @Excel(name = "地层编号")
    private String stratumCode;

    /** 取样类型 */
    @Excel(name = "取样类型")
    private String smapingType;

    /** 颜色 */
    @Excel(name = "颜色")
    private String color;

    /** 状态 */
    @Excel(name = "状态")
    private String status;

    /** 收样人 */
    @Excel(name = "收样人")
    private String receivingUser;

    /** 收样时间 */
    @Excel(name = "收样时间")
    private String receivingTime;

    /** 试验状态 0 已委托  1 已收样  2已分样 */
    @Excel(name = "试验状态 0 已委托  1 已收样  2已分样")
    private Integer smapingStatus;

    /** 样品定名 */
    @Excel(name = "样品定名")
    private String fieldName;

    /** 包含物 */
    @Excel(name = "包含物")
    private String inclusion;

    /** 是否开土 */
    @Excel(name = "是否开土")
    private String isExcavation;

    /** 试验数据 */
    @Excel(name = "试验数据")
    private String data;

    /** 所属委托 */
    @Excel(name = "所属委托")
    private String entrustId;

    /** 所属样品Id */
    @Excel(name = "所属样品Id")
    private String sampingId;

    /** 委托序号 */
    @Excel(name = "委托序号")
    private Integer entrustOrder;

    /** 包装是否完整 */
    @Excel(name = "包装是否完整")
    private Integer isPackagingIntact;

    /** 样签是否完整 */
    @Excel(name = "样签是否完整")
    private Integer areLabelsComplete;

    /** 样品数量 */
    @Excel(name = "样品数量")
    private Integer sampleQuantity;

    /** 样品包装 */
    @Excel(name = "样品包装")
    private String samplePackaging;

    /** 取样类型 */
    @Excel(name = "取样类型")
    private String type;

    /** 批次顺序号 */
    @Excel(name = "批次ID")
    private String batchId;

    /** 批次试样编号 */
    @Excel(name = "批次试样编号")
    private String batchSampleNumber;

    private LocalDateTime samplingTime; //取样日期

    /** 是否为待转正式临时取样。 */
    private Boolean temporary;
    private String temporaryStatus;
    private Integer temporaryVersion;
    private String boreholeId;
    private String temporaryCode;

    public void setId(String id) 
    {
        this.id = id;
    }

    public String getId() 
    {
        return id;
    }
    public void setZkCode(String zkCode) 
    {
        this.zkCode = zkCode;
    }

    public String getZkCode() 
    {
        return zkCode;
    }
    public void setSampingCode(String sampingCode) 
    {
        this.sampingCode = sampingCode;
    }

    public String getSampingCode() 
    {
        return sampingCode;
    }
    public void setSampingDepth(String sampingDepth) 
    {
        this.sampingDepth = sampingDepth;
    }

    public String getSampingDepth() 
    {
        return sampingDepth;
    }
    public void setSampingName(String sampingName) 
    {
        this.sampingName = sampingName;
    }

    public String getSampingName() 
    {
        return sampingName;
    }
    public void setStratumCode(String stratumCode) 
    {
        this.stratumCode = stratumCode;
    }

    public String getStratumCode() 
    {
        return stratumCode;
    }
    public void setSmapingType(String smapingType) 
    {
        this.smapingType = smapingType;
    }

    public String getSmapingType() 
    {
        return smapingType;
    }
    public void setColor(String color) 
    {
        this.color = color;
    }

    public String getColor() 
    {
        return color;
    }
    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }
    public void setReceivingUser(String receivingUser) 
    {
        this.receivingUser = receivingUser;
    }

    public String getReceivingUser() 
    {
        return receivingUser;
    }
    public void setReceivingTime(String receivingTime) 
    {
        this.receivingTime = receivingTime;
    }

    public String getReceivingTime() 
    {
        return receivingTime;
    }
    public void setSmapingStatus(Integer smapingStatus) 
    {
        this.smapingStatus = smapingStatus;
    }

    public Integer getSmapingStatus() 
    {
        return smapingStatus;
    }
    public void setFieldName(String fieldName) 
    {
        this.fieldName = fieldName;
    }

    public String getFieldName() 
    {
        return fieldName;
    }
    public void setInclusion(String inclusion) 
    {
        this.inclusion = inclusion;
    }

    public String getInclusion() 
    {
        return inclusion;
    }
    public void setIsExcavation(String isExcavation) 
    {
        this.isExcavation = isExcavation;
    }

    public String getIsExcavation() 
    {
        return isExcavation;
    }
    public void setData(String data) 
    {
        this.data = data;
    }

    public String getData() 
    {
        return data;
    }
    public void setEntrustId(String entrustId) 
    {
        this.entrustId = entrustId;
    }

    public String getEntrustId() 
    {
        return entrustId;
    }
    public void setSampingId(String sampingId) 
    {
        this.sampingId = sampingId;
    }

    public String getSampingId() 
    {
        return sampingId;
    }
    public void setEntrustOrder(Integer entrustOrder) 
    {
        this.entrustOrder = entrustOrder;
    }

    public Integer getEntrustOrder() 
    {
        return entrustOrder;
    }
    public void setIsPackagingIntact(Integer isPackagingIntact) 
    {
        this.isPackagingIntact = isPackagingIntact;
    }

    public Integer getIsPackagingIntact() 
    {
        return isPackagingIntact;
    }
    public void setAreLabelsComplete(Integer areLabelsComplete) 
    {
        this.areLabelsComplete = areLabelsComplete;
    }

    public Integer getAreLabelsComplete() 
    {
        return areLabelsComplete;
    }
    public void setSampleQuantity(Integer sampleQuantity) 
    {
        this.sampleQuantity = sampleQuantity;
    }

    public Integer getSampleQuantity() 
    {
        return sampleQuantity;
    }
    public void setSamplePackaging(String samplePackaging) 
    {
        this.samplePackaging = samplePackaging;
    }

    public String getSamplePackaging() 
    {
        return samplePackaging;
    }
    public void setType(String type) 
    {
        this.type = type;
    }

    public String getType() 
    {
        return type;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getBatchSampleNumber() {
        return batchSampleNumber;
    }

    public void setBatchSampleNumber(String batchSampleNumber) {
        this.batchSampleNumber = batchSampleNumber;
    }

    public LocalDateTime getSamplingTime() {
        return samplingTime;
    }

    public void setSamplingTime(LocalDateTime samplingTime) {
        this.samplingTime = samplingTime;
    }

    public Boolean getTemporary() { return temporary; }
    public void setTemporary(Boolean temporary) { this.temporary = temporary; }
    public String getTemporaryStatus() { return temporaryStatus; }
    public void setTemporaryStatus(String temporaryStatus) { this.temporaryStatus = temporaryStatus; }
    public Integer getTemporaryVersion() { return temporaryVersion; }
    public void setTemporaryVersion(Integer temporaryVersion) { this.temporaryVersion = temporaryVersion; }
    public String getBoreholeId() { return boreholeId; }
    public void setBoreholeId(String boreholeId) { this.boreholeId = boreholeId; }
    public String getTemporaryCode() { return temporaryCode; }
    public void setTemporaryCode(String temporaryCode) { this.temporaryCode = temporaryCode; }

    @Override
    public String toString() {
        return "ZkEntrustSamping{" +
                "id='" + id + '\'' +
                ", zkCode='" + zkCode + '\'' +
                ", sampingCode='" + sampingCode + '\'' +
                ", sampingDepth='" + sampingDepth + '\'' +
                ", sampingName='" + sampingName + '\'' +
                ", stratumCode='" + stratumCode + '\'' +
                ", smapingType='" + smapingType + '\'' +
                ", color='" + color + '\'' +
                ", status='" + status + '\'' +
                ", receivingUser='" + receivingUser + '\'' +
                ", receivingTime='" + receivingTime + '\'' +
                ", smapingStatus=" + smapingStatus +
                ", fieldName='" + fieldName + '\'' +
                ", inclusion='" + inclusion + '\'' +
                ", isExcavation='" + isExcavation + '\'' +
                ", data='" + data + '\'' +
                ", entrustId='" + entrustId + '\'' +
                ", sampingId='" + sampingId + '\'' +
                ", entrustOrder=" + entrustOrder +
                ", isPackagingIntact=" + isPackagingIntact +
                ", areLabelsComplete=" + areLabelsComplete +
                ", sampleQuantity=" + sampleQuantity +
                ", samplePackaging='" + samplePackaging + '\'' +
                ", type='" + type + '\'' +
                ", batchId=" + batchId +
                ", batchSampleNumber='" + batchSampleNumber + '\'' +
                ", samplingTime=" + samplingTime +
                '}';
    }
}
