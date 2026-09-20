package com.utum.soiltest.domain;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/** 单种标准溶液的一次平行样。 */
@Data
public class GeoSolutionCalibrationTrial implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String itemId;
    private Integer trialNo;
    private BigDecimal standardVolume;
    private BigDecimal referenceVolume;
    private BigDecimal referenceConcentration;
    private BigDecimal calculatedResult;
}
