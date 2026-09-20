package com.utum.soiltest.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/** 一种标准溶液的一条已完成标定结果。 */
@Data
public class GeoSolutionCalibrationResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private String sheetId;
    private String itemId;
    private String recordName;
    private String solutionCode;
    private String solutionName;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date calibrationDate;
    private BigDecimal averageResult;
    private String operatorName;
}
