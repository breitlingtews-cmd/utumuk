package com.utum.soiltest.domain.vo;

import com.utum.soiltest.domain.UkProjectRockPointLoadOriginal;
import lombok.Data;

import java.util.Date;
import java.util.List;

/** 岩石点荷载一组9个试件的录入模型。 */
@Data
public class RockPointLoadGroup {
    private String projectId;
    private String entrustId;
    private String originalSampleNo;
    private String sampleNo;
    private String drillHoleNo;
    private String sampleDepth;
    private String fieldName;
    private String rockColor;
    private String weatheringDegree;
    private String testType;
    private String testState;
    private String executionStandard;
    private Boolean instrumentChecked;
    private Integer completedCount;
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
    private List<UkProjectRockPointLoadOriginal> points;
}
