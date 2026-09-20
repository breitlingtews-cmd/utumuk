package com.utum.soiltest.domain.vo;

import lombok.Data;

/** 项目内岩样快捷填充选项，不作为点荷载记录关联关系保存。 */
@Data
public class RockPointLoadSampleOption {
    private String samplingId;
    private String samplingCode;
    private String batchSampleNumber;
    private String sampleNo;
    private String drillHoleNo;
    private String sampleDepth;
    private String fieldName;
    private String rockColor;
    private String weatheringDegree;
}
