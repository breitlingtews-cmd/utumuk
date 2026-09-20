package com.utum.device.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

/**
 * 项目视频设备对象 uk_camera
 * 
 * @author huangboran
 * @date 2024-04-26
 */
public class UkCamera extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String id;


    /** 所属项目 */
    @Excel(name = "所属项目")
    private String belongProjectId;





    /** 摄像机名称 */
    @Excel(name = "摄像机名称")
    private String cameraName;



    /** 厂商名称 */
    @Excel(name = "厂商名称")
    private String manufacturer;



    /** 摄像机型号 */
    @Excel(name = "摄像机型号")
    private String cameraType;


    /** RTSP流地址 */
    @Excel(name = "RTSP流地址")
    private String rtspAddr;

    public String getId()
    {
        return id;
    }
    public void setId(String id)
    {
        this.id = id;
    }

    public String getBelongProjectId()
    {
        return belongProjectId;
    }
    public void setBelongProjectId(String belongProjectId)
    {
        this.belongProjectId = belongProjectId;
    }



    public String getCameraName() 
    {
        return cameraName;
    }
    public void setCameraName(String cameraName) 
    {
        this.cameraName = cameraName;
    }



    public String getManufacturer() 
    {
        return manufacturer;
    }
    public void setManufacturer(String manufacturer) 
    {
        this.manufacturer = manufacturer;
    }





    public String getCameraType() 
    {
        return cameraType;
    }
    public void setCameraType(String cameraType) 
    {
        this.cameraType = cameraType;
    }





    public String getRtspAddr() 
    {
        return rtspAddr;
    }
    public void setRtspAddr(String rtspAddr) 
    {
        this.rtspAddr = rtspAddr;
    }



    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("belongProjectId", getBelongProjectId())
            .append("cameraName", getCameraName())
            .append("manufacturer", getManufacturer())
            .append("cameraType", getCameraType())
            .append("rtspAddr", getRtspAddr())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())

            .toString();
    }
}
