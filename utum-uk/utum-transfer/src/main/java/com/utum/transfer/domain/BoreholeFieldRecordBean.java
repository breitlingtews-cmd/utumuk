package com.utum.transfer.domain;

import lombok.Data;

/**
 * @author : huangboran
 * @date : 2024-11-08-13:50
 * @description : 现场钻探回次记录
 **/
@Data
public class BoreholeFieldRecordBean {
    private Integer roundTripNumber;
    private String roundTripType;
    private String roundTripDepth;
    private String drillingToolType;
    private String drillingToolDiameter;
    private Double drillingToolLength;
    private Double drillPipeLength;
    private Double drillPiperRemainLength;
    private Double startEndingDepth;
    private String drillingDescription;


}
