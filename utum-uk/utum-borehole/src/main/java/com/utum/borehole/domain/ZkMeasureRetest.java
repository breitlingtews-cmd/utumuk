package com.utum.borehole.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

/**
 * 钻孔复测对象 zk_measure_retest
 * 
 * @author huangboran
 * @date 2024-12-16
 */
public class ZkMeasureRetest extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键id */
    private String id;

    /** 所属钻孔id */
//    @Excel(name = "所属钻孔id")
    private String boreholeId;

    /** 测量钻孔编号 */
    @Excel(name = "钻孔编号")
    private String boreholeCode;

    /** X 坐标东方向 */
    @Excel(name = "投影坐标东/经度")
    private Double coordinateE;

    /** Y 坐标北方向  */
    @Excel(name = "投影坐标北/纬度")
    private Double coordinateN;


    /** 高程 */
    @Excel(name = "钻孔高层(m)")
    private Double altitude;

    /** 地理 */
//    @Excel(name = "地理")
    private String geom;

    /** epsg编号 */
//    @Excel(name = "epsg编号")
    private Integer epsg;

    /** 里程 */
    @Excel(name = "里程")
    private String mileage;

    /**
     * 经度 (忽略数据库映射)
     */
    private Double latitude;

    /**
     * 纬度 (忽略数据库映射)
     */
    private Double longitude;

    public void setId(String id) 
    {
        this.id = id;
    }

    public String getId() 
    {
        return id;
    }
    public void setBoreholeId(String boreholeId) 
    {
        this.boreholeId = boreholeId;
    }

    public String getBoreholeId() 
    {
        return boreholeId;
    }
    public void setBoreholeCode(String boreholeCode) 
    {
        this.boreholeCode = boreholeCode;
    }

    public String getBoreholeCode() 
    {
        return boreholeCode;
    }

    public Double getCoordinateE() {
        return coordinateE;
    }

    public void setCoordinateE(Double coordinateE) {
        this.coordinateE = coordinateE;
    }

    public Double getCoordinateN() {
        return coordinateN;
    }

    public void setCoordinateN(Double coordinateN) {
        this.coordinateN = coordinateN;
    }

    public Double getAltitude() {
        return altitude;
    }

    public void setAltitude(Double altitude) {
        this.altitude = altitude;
    }

    public void setGeom(String geom) {
        this.geom = geom;
    }

    public String getGeom()
    {
        return geom;
    }
    public void setEpsg(Integer epsg) 
    {
        this.epsg = epsg;
    }

    public Integer getEpsg() 
    {
        return epsg;
    }

    public void setMileage(String mileage) 
    {
        this.mileage = mileage;
    }

    public String getMileage() 
    {
        return mileage;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("boreholeId", getBoreholeId())
            .append("boreholeCode", getBoreholeCode())
            .append("altitude", getAltitude())
            .append("coordinateE", getCoordinateE())
            .append("coordinateN", getCoordinateN())
            .append("geom", getGeom())
            .append("epsg", getEpsg())
            .append("mileage", getMileage())
            .append("longitude", getLongitude())
            .append("longitude", getLongitude())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
