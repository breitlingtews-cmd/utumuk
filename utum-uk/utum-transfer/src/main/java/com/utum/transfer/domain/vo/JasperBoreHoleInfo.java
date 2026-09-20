package com.utum.transfer.domain.vo;

import lombok.Data;

/**
 * @author : huangboran
 * @date : 2024-11-08-10:39
 * @description : Jasper钻孔信息
 **/
@Data
public class JasperBoreHoleInfo {
    private String boreholeCode;
    //钻孔设计深度
    private String boreDepth;
    //孔口标高，使用测量的标高，不使用设计的
    private Double altitude;
    //钻孔设计标高
    private Double orificeElevation;
    //孔口直径
    private Double holeDiameter;
    //东方向坐标
    private Double coordinateE;
    //北方向坐标
    private Double coordinateN;
    //钻孔测量时间
    private String measureTime;
    //测量里程
    private String mileage;
    //稳定水位测量时间
    private String stableWaterTime;
    private String openHoleTime;
    private String drillCaptain;
    private String endHoleTime;
    private Double firstWaterLevel;
    private Double stableWaterLevel;

}
