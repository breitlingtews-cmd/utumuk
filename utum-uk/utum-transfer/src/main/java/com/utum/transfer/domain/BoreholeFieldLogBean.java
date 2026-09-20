package com.utum.transfer.domain;

import lombok.Data;

/**
 * @author : huangboran
 * @date : 2024-11-07-16:05
 * @description : 编录导出记录
 **/
@Data
public class BoreholeFieldLogBean {

    private String stratumCode;
    private Double stratumTopDepth;
    private Double stratumBottomDepth;
    private String geologicalAge;
    private String geologicalOrigin;
    private String recoveryRatio;
    private String stratumName;
    private String fullDescription;
    private String samplingCode;
    private String samplingDepth;
    private String testDepth;
    private String totalBlowCount;
}
