package com.utum.soiltest.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.common.core.domain.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/** 全局共享的标准溶液标定记录表。 */
@Data
public class GeoSolutionCalibrationSheet extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String id;
    private String projectId;
    private String recordName;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date calibrationDate;
    private Long operatorId;
    private String operatorName;
    private String status;
    private Integer completedCount;
    private Integer itemCount;
    private Integer version;
    private String delFlag;
    private List<GeoSolutionCalibrationItem> items;

    private BigDecimal hclResult;
    private BigDecimal naohResult;
    private BigDecimal edtaResult;
    private BigDecimal agno3Result;

    /** 新建单溶液记录时使用，非主表字段。 */
    private String solutionDefinitionId;
    private String customSolutionName;

    /** 单溶液记录的列表摘要，历史组合记录仍使用上面的四种结果字段。 */
    private String solutionCode;
    private String solutionName;
    private BigDecimal calibrationResult;

    /** 列表批量导出的可选记录ID。 */
    private List<String> ids;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date startDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endDate;
}
