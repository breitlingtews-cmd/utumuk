package com.utum.soiltest.domain;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/** 标定记录中的一种标准溶液。 */
@Data
public class GeoSolutionCalibrationItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String sheetId;
    private String solutionDefinitionId;
    private String solutionCode;
    private String solutionName;
    private BigDecimal nominalConcentration;
    private String referenceSolutionName;
    private String referenceSourceCode;
    private BigDecimal referenceConcentration;
    private BigDecimal referenceConcentrationAuto;
    private String referenceConcentrationOverridden;
    private BigDecimal referenceVolume;
    private BigDecimal formulaFactor;
    private BigDecimal averageResult;
    private String builtIn;
    private String status;
    private Integer sortOrder;
    private String remark;
    private List<GeoSolutionCalibrationTrial> trials;
}
