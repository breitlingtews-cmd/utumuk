package com.utum.soiltest.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.common.core.domain.BaseEntity;
import lombok.Data;

import java.util.Date;

/** 全局共享的溶液配制记录。 */
@Data
public class GeoSolutionPreparation extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String id;
    private String projectId;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date preparationDate;
    private String solutionName;
    private String preparedConcentration;
    private String concentrationUnit;
    private String standardized;
    private String standardizedConcentration;
    private Long operatorId;
    private String operatorName;
    private String delFlag;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date startDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endDate;
}
