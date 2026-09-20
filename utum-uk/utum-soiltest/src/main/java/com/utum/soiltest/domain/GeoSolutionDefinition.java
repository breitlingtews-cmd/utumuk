package com.utum.soiltest.domain;

import com.utum.common.core.domain.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;

/** 标准溶液模板。 */
@Data
public class GeoSolutionDefinition extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String id;
    private String projectId;
    private String solutionCode;
    private String solutionName;
    private BigDecimal nominalConcentration;
    private String referenceSolutionName;
    private String referenceSourceCode;
    private BigDecimal referenceConcentration;
    private BigDecimal referenceVolume;
    private BigDecimal formulaFactor;
    private String allowReferenceOverride;
    private String builtIn;
    private String status;
    private Integer sortOrder;
    private String delFlag;
}
