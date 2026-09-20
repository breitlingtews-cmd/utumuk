package com.utum.soiltest.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.common.annotation.Excel;
import com.utum.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * 委托批次管理对象 uk_entrust_batch
 * 
 * @author huangboran
 * @date 2024-08-22
 */
public class UkEntrustBatchVo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 委托批次主键 */
    private String id;

    /** 委托id */
    @Excel(name = "委托id")
    private String entrustId;


    /** 委托单类型（试验类型） */
    @Excel(name = "委托单类型", readConverterExp = "试验类型")
    private String orderType;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "委托时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date entrustDate;

    /** 试验批号 */
    @Excel(name = "试验批号")
    private String testBatchNumber;

    /** 试验编号 */
    @Excel(name = "试验编号")
    private String testNumber;

    /** 样品起始编号 */
    @Excel(name = "样品起始编号")
    private String sampleNumber;

    /** 收样日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "收样日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date sampleCollectionDate;

    /** 送样日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "送样日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date sampleDeliveryDate;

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

    public Date getEntrustDate() {
        return entrustDate;
    }

    public void setEntrustDate(Date entrustDate) {
        this.entrustDate = entrustDate;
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
            .append("entrustDate", getEntrustDate())
            .toString();
    }
}
