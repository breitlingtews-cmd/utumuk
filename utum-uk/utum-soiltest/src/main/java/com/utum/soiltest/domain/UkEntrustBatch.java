package com.utum.soiltest.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * 委托批次管理对象 uk_entrust_batch
 * 
 * @author huangboran
 * @date 2024-08-22
 */
public class UkEntrustBatch extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 委托批次主键 */
    private String id;

    /** 委托id */
    @Excel(name = "委托id")
    @NotNull(message = "关联委托不能为空")
    private String entrustId;

    /** 委托单类型（试验类型） */
    @Excel(name = "委托单类型", readConverterExp = "试验类型")
    @NotNull(message = "委托单类型不能为空")
    private String orderType;

    /** 试验批号 */
    @Excel(name = "试验批号")
    @Pattern(regexp = "^[SWR]\\d{2}-\\d{3}$", message = "试验批号不符合规则")
    private String testBatchNumber;

    /** 试验编号 */
    @Excel(name = "试验编号")
    @Pattern(regexp = "^[SWR]\\d{2}-\\d{3}$", message = "试验编号不符合规则")
    private String testNumber;

    /** 样品起始编号 */
    @Excel(name = "样品起始编号")
    @Pattern(regexp = "^[SWR]\\d{2}-\\d{5}$", message = "样品起始编号不符合规则")
    private String sampleNumber;

    /** 收样日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "收样日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date sampleCollectionDate;

    /** 送样日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "送样日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date sampleDeliveryDate;

    @NotNull(message = "所属项目不能为空")
    private String belongProjectId;

    public void setId(String id) 
    {
        this.id = id;
    }

    public String getId() 
    {
        return id;
    }
    public void setEntrustId(String entrustId) 
    {
        this.entrustId = entrustId;
    }

    public String getEntrustId() 
    {
        return entrustId;
    }
    public void setOrderType(String orderType) 
    {
        this.orderType = orderType;
    }

    public String getOrderType() 
    {
        return orderType;
    }
    public void setTestBatchNumber(String testBatchNumber) 
    {
        this.testBatchNumber = testBatchNumber;
    }

    public String getTestBatchNumber() 
    {
        return testBatchNumber;
    }
    public void setTestNumber(String testNumber) 
    {
        this.testNumber = testNumber;
    }

    public String getTestNumber() 
    {
        return testNumber;
    }
    public void setSampleNumber(String sampleNumber) 
    {
        this.sampleNumber = sampleNumber;
    }

    public String getSampleNumber() 
    {
        return sampleNumber;
    }
    public void setSampleCollectionDate(Date sampleCollectionDate) 
    {
        this.sampleCollectionDate = sampleCollectionDate;
    }

    public Date getSampleCollectionDate() 
    {
        return sampleCollectionDate;
    }
    public void setSampleDeliveryDate(Date sampleDeliveryDate) 
    {
        this.sampleDeliveryDate = sampleDeliveryDate;
    }

    public Date getSampleDeliveryDate() 
    {
        return sampleDeliveryDate;
    }

    public String getBelongProjectId() {
        return belongProjectId;
    }

    public void setBelongProjectId(String belongProjectId) {
        this.belongProjectId = belongProjectId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("entrustId", getEntrustId())
            .append("orderType", getOrderType())
            .append("testBatchNumber", getTestBatchNumber())
            .append("testNumber", getTestNumber())
            .append("sampleNumber", getSampleNumber())
            .append("sampleCollectionDate", getSampleCollectionDate())
            .append("sampleDeliveryDate", getSampleDeliveryDate())
            .append("belongProjectId", getBelongProjectId())
            .toString();
    }
}
