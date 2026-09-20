package com.utum.transfer.domain.dto.boreholeLog;

import com.utum.borehole.domain.ZkInsituTest;
import com.utum.borehole.domain.ZkSampling;
import lombok.Data;


import java.util.List;

@Data
public class DrillLogDataDTO {

    private String title;

    private String x;

    private String y;

    /**
     * 开工日期
     * 要求 XXXX.XX.XX 格式
     */
    private String startDate;

    /**
     * 竣工日期
     * 要求 XXXX.XX.XX 格式
     */
    private String endDate;

    /**
     * 线别
     */
    private String lineName;
    /**
     * 钻孔编号
     */
    private String boreholeNumber;
    /**
     * 初见水位深度
     */
    private String initialWaterLevelDepth;
    /**
     * 稳定水位深度
     */
    private String fixedWaterLevelDepth;

    /**
     * 稳定水位日期
     */
    private String fixedWaterLevelDate;
    /**
     * 工程名称
     */
    private String projectName;
    /**
     * 孔口高程
     */
    private Double orificeElevation;
    /**
     * 里程桩号
     */
    private String pileNumber;
    /**
     * 与轴线关系
     */
    private String axisRelation;

    /**
     * 地层信息
     */
    private List<DrillStratumDTO> stratums;

    private List<ZkInsituTest> zkInsituTests;

    private List<ZkSampling> zkSamplings;

    /**
     * 工点名称(桩号里程)
     */
    private String stationName;

    /**
     * 孔口直径
     */
    private Double holeDiameter;

    /**
     * 钻孔类型
     */
    private String boreType;

    /**
     * 钻孔性质
     */
    private String boreholeProperty;

}
