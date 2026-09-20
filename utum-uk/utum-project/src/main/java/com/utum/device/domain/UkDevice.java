package com.utum.device.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

/**
 * 设备对象 uk_device
 * 
 * @author huangboran
 * @date 2024-04-26
 */
public class UkDevice extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 设备id */
    private String id;

    /** 设备名称 */
    @Excel(name = "设备名称")
    private String deviceName;

    /** 管理编号 */
    @Excel(name = "管理编号")
    private String deviceCode;

    /** 设备类型 1勘探设备 2 土木实验设备 */
    @Excel(name = "设备类型 1勘探设备 2 土木实验设备")
    private String deviceType;

    /** 设备制造商 */
    @Excel(name = "设备制造商")
    private String manufacturer;

    /** 购入日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "购入日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date purchaseDate;

    /** 设备状态 */
    @Excel(name = "设备状态")
    private String deviceStatus;

    /** 设备备注 */
    @Excel(name = "设备备注")
    private String deviceRemark;

    public void setId(String id)
    {
        this.id = id;
    }

    public String getId()
    {
        return id;
    }
    public void setDeviceName(String deviceName) 
    {
        this.deviceName = deviceName;
    }

    public String getDeviceName() 
    {
        return deviceName;
    }
    public void setDeviceCode(String deviceCode) 
    {
        this.deviceCode = deviceCode;
    }

    public String getDeviceCode() 
    {
        return deviceCode;
    }
    public void setDeviceType(String deviceType) 
    {
        this.deviceType = deviceType;
    }

    public String getDeviceType() 
    {
        return deviceType;
    }
    public void setManufacturer(String manufacturer) 
    {
        this.manufacturer = manufacturer;
    }

    public String getManufacturer() 
    {
        return manufacturer;
    }
    public void setPurchaseDate(Date purchaseDate) 
    {
        this.purchaseDate = purchaseDate;
    }

    public Date getPurchaseDate() 
    {
        return purchaseDate;
    }
    public void setDeviceStatus(String deviceStatus) 
    {
        this.deviceStatus = deviceStatus;
    }

    public String getDeviceStatus() 
    {
        return deviceStatus;
    }
    public void setDeviceRemark(String deviceRemark) 
    {
        this.deviceRemark = deviceRemark;
    }

    public String getDeviceRemark() 
    {
        return deviceRemark;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("deviceName", getDeviceName())
            .append("deviceCode", getDeviceCode())
            .append("deviceType", getDeviceType())
            .append("manufacturer", getManufacturer())
            .append("purchaseDate", getPurchaseDate())
            .append("deviceStatus", getDeviceStatus())
            .append("deviceRemark", getDeviceRemark())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
