package com.utum.soiltest.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/** 水腐蚀、土易溶盐临时取样。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ZkTemporarySampling extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String id;
    private String projectId;
    private String sourceBusinessType;
    private String temporaryCode;
    private String samplingType;
    private String boreholeId;
    private String boreholeHint;
    private String samplingCode;
    private BigDecimal topDepth;
    private BigDecimal bottomDepth;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime samplingTime;
    private String soilSampleType;
    private String waterSampleType;
    private String stratumName;
    private String description;
    private String sampleRqCode;
    private String samplingTool;
    private String imageUrl;
    private String status;
    private Integer version;
    private String convertedBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date convertedTime;
    private String delFlag;

    /** 关联钻孔编号，仅用于展示。 */
    private String boreholeCode;
    /** 是否已经录入任一过程数据，仅用于展示和作废校验。 */
    private Boolean hasProcessData;
}
