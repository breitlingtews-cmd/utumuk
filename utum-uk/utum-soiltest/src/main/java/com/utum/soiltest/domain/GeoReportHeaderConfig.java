package com.utum.soiltest.domain;

import com.utum.common.core.domain.BaseEntity;

/**
 * 成果表表头配置对象 geo_report_header_config
 *
 * @author codex
 * @date 2026-06-12
 */
public class GeoReportHeaderConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 项目ID */
    private String projectId;

    /** 样品ID（水腐蚀性、土中易溶盐按样品配置） */
    private String sampleId;

    /** 业务类型：1=岩土试验 */
    private String businessType;

    /** 委托单位 */
    private String entrustingOrganization;

    /** 工程名称 */
    private String projectName;

    /** 试验编号 */
    private String testNumber;

    /** 报告日期 */
    private String reportDate;

    /** 送样日期 */
    private String submitDate;

    /** 试验日期 */
    private String testDate;

    /** 试样编号 */
    private String sampleNumber;

    /** 钻孔编号 */
    private String boreholeCode;

    /** 样品来源（水样来源） */
    private String sampleSource;

    /** 样品深度（水样深度/土样深度） */
    private String sampleDepth;

    /** 原始记录执行标准 */
    private String executionStandard;

    /** 岩石点荷载原始记录是否勾选仪器设备 */
    private Boolean instrumentChecked;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getSampleId() {
        return sampleId;
    }

    public void setSampleId(String sampleId) {
        this.sampleId = sampleId;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getEntrustingOrganization() {
        return entrustingOrganization;
    }

    public void setEntrustingOrganization(String entrustingOrganization) {
        this.entrustingOrganization = entrustingOrganization;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getTestNumber() {
        return testNumber;
    }

    public void setTestNumber(String testNumber) {
        this.testNumber = testNumber;
    }

    public String getReportDate() {
        return reportDate;
    }

    public void setReportDate(String reportDate) {
        this.reportDate = reportDate;
    }

    public String getSubmitDate() {
        return submitDate;
    }

    public void setSubmitDate(String submitDate) {
        this.submitDate = submitDate;
    }

    public String getTestDate() {
        return testDate;
    }

    public void setTestDate(String testDate) {
        this.testDate = testDate;
    }

    public String getSampleNumber() {
        return sampleNumber;
    }

    public void setSampleNumber(String sampleNumber) {
        this.sampleNumber = sampleNumber;
    }

    public String getBoreholeCode() {
        return boreholeCode;
    }

    public void setBoreholeCode(String boreholeCode) {
        this.boreholeCode = boreholeCode;
    }

    public String getSampleSource() {
        return sampleSource;
    }

    public void setSampleSource(String sampleSource) {
        this.sampleSource = sampleSource;
    }

    public String getSampleDepth() {
        return sampleDepth;
    }

    public void setSampleDepth(String sampleDepth) {
        this.sampleDepth = sampleDepth;
    }

    public String getExecutionStandard() {
        return executionStandard;
    }

    public void setExecutionStandard(String executionStandard) {
        this.executionStandard = executionStandard;
    }

    public Boolean getInstrumentChecked() {
        return instrumentChecked;
    }

    public void setInstrumentChecked(Boolean instrumentChecked) {
        this.instrumentChecked = instrumentChecked;
    }
}
