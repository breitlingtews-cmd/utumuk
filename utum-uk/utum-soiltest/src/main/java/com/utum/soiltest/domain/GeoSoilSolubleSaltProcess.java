package com.utum.soiltest.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.common.core.domain.BaseEntity;

/**
 * 土的易溶盐试验过程数据对象 geo_soil_soluble_salt_process
 * 
 * @author utum
 * @date 2025-12-30
 */
public class GeoSoilSolubleSaltProcess extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 项目ID */
    private String projectId;

    /** 委托ID */
    private String entrustId;

    /** 批次ID */
    private String batchId;

    /** 样品ID */
    private String sampleId;

    /** 样品编号 */
    private String sampleNo;

    // ===== 样品稀释倍数（PH及空白占位行除外） =====
    private BigDecimal hco3PhenolDilutionFactor;
    private BigDecimal hco3MethylDilutionFactor;
    private BigDecimal clDilutionFactor;
    private BigDecimal totalAlkaliDilutionFactor;
    private BigDecimal caDilutionFactor;
    private BigDecimal mgDilutionFactor;
    private BigDecimal so4DilutionFactor;
    private BigDecimal co3DilutionFactor;

    /** 执行标准 */
    private String standardType;

    /** 风干试样含水率ω(%) */
    private BigDecimal waterContent;

    /** 湿土重（含盒），单位g */
    private BigDecimal wetSoilBoxWeight;

    /** 干土重（含盒），单位g */
    private BigDecimal drySoilBoxWeight;

    /** 盒重，单位g */
    private BigDecimal boxWeight;

    /** PH温度 */
    private BigDecimal phTemperature;

    /** PH值 */
    private BigDecimal phValue;

    // ===== HCO3酚酞 =====
    private BigDecimal hco3PhenolInitA;
    private BigDecimal hco3PhenolFinalA;
    private BigDecimal hco3PhenolInitB;
    private BigDecimal hco3PhenolFinalB;
    private BigDecimal hco3PhenolBlankInit;
    private BigDecimal hco3PhenolBlankFinal;
    private BigDecimal hco3PhenolMolar;
    private String hco3PhenolEquiv;

    // ===== HCO3甲基橙 =====
    private BigDecimal hco3MethylInitA;
    private BigDecimal hco3MethylFinalA;
    private BigDecimal hco3MethylInitB;
    private BigDecimal hco3MethylFinalB;
    private BigDecimal hco3MethylBlankInit;
    private BigDecimal hco3MethylBlankFinal;
    private BigDecimal hco3MethylMolar;
    private String hco3MethylEquiv;

    // ===== CO2游离 =====
    private BigDecimal co2FreeInitA;
    private BigDecimal co2FreeFinalA;
    private BigDecimal co2FreeInitB;
    private BigDecimal co2FreeFinalB;
    private BigDecimal co2FreeBlankInit;
    private BigDecimal co2FreeBlankFinal;
    private BigDecimal co2FreeMolar;
    private String co2FreeEquiv;

    // ===== Cl-氯离子 =====
    private BigDecimal clInitA;
    private BigDecimal clFinalA;
    private BigDecimal clInitB;
    private BigDecimal clFinalB;
    private BigDecimal clBlankInit;
    private BigDecimal clBlankFinal;
    private BigDecimal clMolar;
    private String clEquiv;

    // ===== 1/2总碱 =====
    private BigDecimal totalAlkaliInitA;
    private BigDecimal totalAlkaliFinalA;
    private BigDecimal totalAlkaliInitB;
    private BigDecimal totalAlkaliFinalB;
    private BigDecimal totalAlkaliBlankInit;
    private BigDecimal totalAlkaliBlankFinal;
    private BigDecimal totalAlkaliMolar;
    private String totalAlkaliEquiv;

    // ===== 1/2Ca2+ 钙离子 =====
    private BigDecimal caInitA;
    private BigDecimal caFinalA;
    private BigDecimal caInitB;
    private BigDecimal caFinalB;
    private BigDecimal caBlankInit;
    private BigDecimal caBlankFinal;
    private BigDecimal caMolar;
    private String caEquiv;

    // ===== 1/2Mg2+ 镁离子 =====
    private BigDecimal mgInitA;
    private BigDecimal mgFinalA;
    private BigDecimal mgInitB;
    private BigDecimal mgFinalB;
    private BigDecimal mgBlankInit;
    private BigDecimal mgBlankFinal;
    private BigDecimal mgMolar;
    private String mgEquiv;

    // ===== 1/2SO42- 硫酸根 =====
    private BigDecimal so4InitA;
    private BigDecimal so4FinalA;
    private BigDecimal so4InitB;
    private BigDecimal so4FinalB;
    private BigDecimal so4BlankInit;
    private BigDecimal so4BlankFinal;
    private BigDecimal so4Molar;
    private String so4Equiv;

    // ===== 1/2CO32- 碳酸根 =====
    private BigDecimal co3InitA;
    private BigDecimal co3FinalA;
    private BigDecimal co3InitB;
    private BigDecimal co3FinalB;
    private BigDecimal co3BlankInit;
    private BigDecimal co3BlankFinal;
    private BigDecimal co3Molar;
    private String co3Equiv;

    // ===== 离子结果值（用于报表） =====
    // CO32- 碳酸根结果
    private BigDecimal co3MmolKg;
    private BigDecimal co3Percent;
    private BigDecimal co3MgKg;
    // HCO3- 碳酸氢根结果
    private BigDecimal hco3MmolKg;
    private BigDecimal hco3Percent;
    private BigDecimal hco3MgKg;
    // Cl- 氯离子结果
    private BigDecimal clMmolKg;
    private BigDecimal clPercent;
    private BigDecimal clMgKg;
    // SO42- 硫酸根结果
    private BigDecimal so4MmolKg;
    private BigDecimal so4Percent;
    private BigDecimal so4MgKg;
    // Ca2+ 钙离子结果
    private BigDecimal caMmolKg;
    private BigDecimal caPercent;
    private BigDecimal caMgKg;
    // Mg2+ 镁离子结果
    private BigDecimal mgMmolKg;
    private BigDecimal mgPercent;
    private BigDecimal mgMgKg;

    /** 试验者用户ID */
    private Long testerId;

    /** 试验者名称（非数据库字段） */
    private String testerName;

    /** 校审者用户ID */
    private Long reviewerId;

    /** 校审者名称（非数据库字段） */
    private String reviewerName;

    /** 试验日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date testDate;

    /** 删除标志 */
    private String delFlag;

    // ===== Getters and Setters =====
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProjectId() { return projectId; }
    public void setProjectId(String projectId) { this.projectId = projectId; }

    public String getEntrustId() { return entrustId; }
    public void setEntrustId(String entrustId) { this.entrustId = entrustId; }

    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }

    public String getSampleId() { return sampleId; }
    public void setSampleId(String sampleId) { this.sampleId = sampleId; }

    public String getSampleNo() { return sampleNo; }
    public void setSampleNo(String sampleNo) { this.sampleNo = sampleNo; }

    public BigDecimal getHco3PhenolDilutionFactor() { return hco3PhenolDilutionFactor; }
    public void setHco3PhenolDilutionFactor(BigDecimal value) { this.hco3PhenolDilutionFactor = value; }
    public BigDecimal getHco3MethylDilutionFactor() { return hco3MethylDilutionFactor; }
    public void setHco3MethylDilutionFactor(BigDecimal value) { this.hco3MethylDilutionFactor = value; }
    public BigDecimal getClDilutionFactor() { return clDilutionFactor; }
    public void setClDilutionFactor(BigDecimal value) { this.clDilutionFactor = value; }
    public BigDecimal getTotalAlkaliDilutionFactor() { return totalAlkaliDilutionFactor; }
    public void setTotalAlkaliDilutionFactor(BigDecimal value) { this.totalAlkaliDilutionFactor = value; }
    public BigDecimal getCaDilutionFactor() { return caDilutionFactor; }
    public void setCaDilutionFactor(BigDecimal value) { this.caDilutionFactor = value; }
    public BigDecimal getMgDilutionFactor() { return mgDilutionFactor; }
    public void setMgDilutionFactor(BigDecimal value) { this.mgDilutionFactor = value; }
    public BigDecimal getSo4DilutionFactor() { return so4DilutionFactor; }
    public void setSo4DilutionFactor(BigDecimal value) { this.so4DilutionFactor = value; }
    public BigDecimal getCo3DilutionFactor() { return co3DilutionFactor; }
    public void setCo3DilutionFactor(BigDecimal value) { this.co3DilutionFactor = value; }

    public String getStandardType() { return standardType; }
    public void setStandardType(String standardType) { this.standardType = standardType; }

    public BigDecimal getWaterContent() { return waterContent; }
    public void setWaterContent(BigDecimal waterContent) { this.waterContent = waterContent; }

    public BigDecimal getWetSoilBoxWeight() { return wetSoilBoxWeight; }
    public void setWetSoilBoxWeight(BigDecimal wetSoilBoxWeight) { this.wetSoilBoxWeight = wetSoilBoxWeight; }

    public BigDecimal getDrySoilBoxWeight() { return drySoilBoxWeight; }
    public void setDrySoilBoxWeight(BigDecimal drySoilBoxWeight) { this.drySoilBoxWeight = drySoilBoxWeight; }

    public BigDecimal getBoxWeight() { return boxWeight; }
    public void setBoxWeight(BigDecimal boxWeight) { this.boxWeight = boxWeight; }

    public BigDecimal getPhTemperature() { return phTemperature; }
    public void setPhTemperature(BigDecimal phTemperature) { this.phTemperature = phTemperature; }

    public BigDecimal getPhValue() { return phValue; }
    public void setPhValue(BigDecimal phValue) { this.phValue = phValue; }

    // HCO3酚酞
    public BigDecimal getHco3PhenolInitA() { return hco3PhenolInitA; }
    public void setHco3PhenolInitA(BigDecimal hco3PhenolInitA) { this.hco3PhenolInitA = hco3PhenolInitA; }
    public BigDecimal getHco3PhenolFinalA() { return hco3PhenolFinalA; }
    public void setHco3PhenolFinalA(BigDecimal hco3PhenolFinalA) { this.hco3PhenolFinalA = hco3PhenolFinalA; }
    public BigDecimal getHco3PhenolInitB() { return hco3PhenolInitB; }
    public void setHco3PhenolInitB(BigDecimal hco3PhenolInitB) { this.hco3PhenolInitB = hco3PhenolInitB; }
    public BigDecimal getHco3PhenolFinalB() { return hco3PhenolFinalB; }
    public void setHco3PhenolFinalB(BigDecimal hco3PhenolFinalB) { this.hco3PhenolFinalB = hco3PhenolFinalB; }
    public BigDecimal getHco3PhenolBlankInit() { return hco3PhenolBlankInit; }
    public void setHco3PhenolBlankInit(BigDecimal hco3PhenolBlankInit) { this.hco3PhenolBlankInit = hco3PhenolBlankInit; }
    public BigDecimal getHco3PhenolBlankFinal() { return hco3PhenolBlankFinal; }
    public void setHco3PhenolBlankFinal(BigDecimal hco3PhenolBlankFinal) { this.hco3PhenolBlankFinal = hco3PhenolBlankFinal; }
    public BigDecimal getHco3PhenolMolar() { return hco3PhenolMolar; }
    public void setHco3PhenolMolar(BigDecimal hco3PhenolMolar) { this.hco3PhenolMolar = hco3PhenolMolar; }
    public String getHco3PhenolEquiv() { return hco3PhenolEquiv; }
    public void setHco3PhenolEquiv(String hco3PhenolEquiv) { this.hco3PhenolEquiv = hco3PhenolEquiv; }

    // HCO3甲基橙
    public BigDecimal getHco3MethylInitA() { return hco3MethylInitA; }
    public void setHco3MethylInitA(BigDecimal hco3MethylInitA) { this.hco3MethylInitA = hco3MethylInitA; }
    public BigDecimal getHco3MethylFinalA() { return hco3MethylFinalA; }
    public void setHco3MethylFinalA(BigDecimal hco3MethylFinalA) { this.hco3MethylFinalA = hco3MethylFinalA; }
    public BigDecimal getHco3MethylInitB() { return hco3MethylInitB; }
    public void setHco3MethylInitB(BigDecimal hco3MethylInitB) { this.hco3MethylInitB = hco3MethylInitB; }
    public BigDecimal getHco3MethylFinalB() { return hco3MethylFinalB; }
    public void setHco3MethylFinalB(BigDecimal hco3MethylFinalB) { this.hco3MethylFinalB = hco3MethylFinalB; }
    public BigDecimal getHco3MethylBlankInit() { return hco3MethylBlankInit; }
    public void setHco3MethylBlankInit(BigDecimal hco3MethylBlankInit) { this.hco3MethylBlankInit = hco3MethylBlankInit; }
    public BigDecimal getHco3MethylBlankFinal() { return hco3MethylBlankFinal; }
    public void setHco3MethylBlankFinal(BigDecimal hco3MethylBlankFinal) { this.hco3MethylBlankFinal = hco3MethylBlankFinal; }
    public BigDecimal getHco3MethylMolar() { return hco3MethylMolar; }
    public void setHco3MethylMolar(BigDecimal hco3MethylMolar) { this.hco3MethylMolar = hco3MethylMolar; }
    public String getHco3MethylEquiv() { return hco3MethylEquiv; }
    public void setHco3MethylEquiv(String hco3MethylEquiv) { this.hco3MethylEquiv = hco3MethylEquiv; }

    // CO2游离
    public BigDecimal getCo2FreeInitA() { return co2FreeInitA; }
    public void setCo2FreeInitA(BigDecimal co2FreeInitA) { this.co2FreeInitA = co2FreeInitA; }
    public BigDecimal getCo2FreeFinalA() { return co2FreeFinalA; }
    public void setCo2FreeFinalA(BigDecimal co2FreeFinalA) { this.co2FreeFinalA = co2FreeFinalA; }
    public BigDecimal getCo2FreeInitB() { return co2FreeInitB; }
    public void setCo2FreeInitB(BigDecimal co2FreeInitB) { this.co2FreeInitB = co2FreeInitB; }
    public BigDecimal getCo2FreeFinalB() { return co2FreeFinalB; }
    public void setCo2FreeFinalB(BigDecimal co2FreeFinalB) { this.co2FreeFinalB = co2FreeFinalB; }
    public BigDecimal getCo2FreeBlankInit() { return co2FreeBlankInit; }
    public void setCo2FreeBlankInit(BigDecimal co2FreeBlankInit) { this.co2FreeBlankInit = co2FreeBlankInit; }
    public BigDecimal getCo2FreeBlankFinal() { return co2FreeBlankFinal; }
    public void setCo2FreeBlankFinal(BigDecimal co2FreeBlankFinal) { this.co2FreeBlankFinal = co2FreeBlankFinal; }
    public BigDecimal getCo2FreeMolar() { return co2FreeMolar; }
    public void setCo2FreeMolar(BigDecimal co2FreeMolar) { this.co2FreeMolar = co2FreeMolar; }
    public String getCo2FreeEquiv() { return co2FreeEquiv; }
    public void setCo2FreeEquiv(String co2FreeEquiv) { this.co2FreeEquiv = co2FreeEquiv; }

    // Cl-氯离子
    public BigDecimal getClInitA() { return clInitA; }
    public void setClInitA(BigDecimal clInitA) { this.clInitA = clInitA; }
    public BigDecimal getClFinalA() { return clFinalA; }
    public void setClFinalA(BigDecimal clFinalA) { this.clFinalA = clFinalA; }
    public BigDecimal getClInitB() { return clInitB; }
    public void setClInitB(BigDecimal clInitB) { this.clInitB = clInitB; }
    public BigDecimal getClFinalB() { return clFinalB; }
    public void setClFinalB(BigDecimal clFinalB) { this.clFinalB = clFinalB; }
    public BigDecimal getClBlankInit() { return clBlankInit; }
    public void setClBlankInit(BigDecimal clBlankInit) { this.clBlankInit = clBlankInit; }
    public BigDecimal getClBlankFinal() { return clBlankFinal; }
    public void setClBlankFinal(BigDecimal clBlankFinal) { this.clBlankFinal = clBlankFinal; }
    public BigDecimal getClMolar() { return clMolar; }
    public void setClMolar(BigDecimal clMolar) { this.clMolar = clMolar; }
    public String getClEquiv() { return clEquiv; }
    public void setClEquiv(String clEquiv) { this.clEquiv = clEquiv; }

    // 1/2总碱
    public BigDecimal getTotalAlkaliInitA() { return totalAlkaliInitA; }
    public void setTotalAlkaliInitA(BigDecimal totalAlkaliInitA) { this.totalAlkaliInitA = totalAlkaliInitA; }
    public BigDecimal getTotalAlkaliFinalA() { return totalAlkaliFinalA; }
    public void setTotalAlkaliFinalA(BigDecimal totalAlkaliFinalA) { this.totalAlkaliFinalA = totalAlkaliFinalA; }
    public BigDecimal getTotalAlkaliInitB() { return totalAlkaliInitB; }
    public void setTotalAlkaliInitB(BigDecimal totalAlkaliInitB) { this.totalAlkaliInitB = totalAlkaliInitB; }
    public BigDecimal getTotalAlkaliFinalB() { return totalAlkaliFinalB; }
    public void setTotalAlkaliFinalB(BigDecimal totalAlkaliFinalB) { this.totalAlkaliFinalB = totalAlkaliFinalB; }
    public BigDecimal getTotalAlkaliBlankInit() { return totalAlkaliBlankInit; }
    public void setTotalAlkaliBlankInit(BigDecimal totalAlkaliBlankInit) { this.totalAlkaliBlankInit = totalAlkaliBlankInit; }
    public BigDecimal getTotalAlkaliBlankFinal() { return totalAlkaliBlankFinal; }
    public void setTotalAlkaliBlankFinal(BigDecimal totalAlkaliBlankFinal) { this.totalAlkaliBlankFinal = totalAlkaliBlankFinal; }
    public BigDecimal getTotalAlkaliMolar() { return totalAlkaliMolar; }
    public void setTotalAlkaliMolar(BigDecimal totalAlkaliMolar) { this.totalAlkaliMolar = totalAlkaliMolar; }
    public String getTotalAlkaliEquiv() { return totalAlkaliEquiv; }
    public void setTotalAlkaliEquiv(String totalAlkaliEquiv) { this.totalAlkaliEquiv = totalAlkaliEquiv; }

    // 1/2Ca2+ 钙离子
    public BigDecimal getCaInitA() { return caInitA; }
    public void setCaInitA(BigDecimal caInitA) { this.caInitA = caInitA; }
    public BigDecimal getCaFinalA() { return caFinalA; }
    public void setCaFinalA(BigDecimal caFinalA) { this.caFinalA = caFinalA; }
    public BigDecimal getCaInitB() { return caInitB; }
    public void setCaInitB(BigDecimal caInitB) { this.caInitB = caInitB; }
    public BigDecimal getCaFinalB() { return caFinalB; }
    public void setCaFinalB(BigDecimal caFinalB) { this.caFinalB = caFinalB; }
    public BigDecimal getCaBlankInit() { return caBlankInit; }
    public void setCaBlankInit(BigDecimal caBlankInit) { this.caBlankInit = caBlankInit; }
    public BigDecimal getCaBlankFinal() { return caBlankFinal; }
    public void setCaBlankFinal(BigDecimal caBlankFinal) { this.caBlankFinal = caBlankFinal; }
    public BigDecimal getCaMolar() { return caMolar; }
    public void setCaMolar(BigDecimal caMolar) { this.caMolar = caMolar; }
    public String getCaEquiv() { return caEquiv; }
    public void setCaEquiv(String caEquiv) { this.caEquiv = caEquiv; }

    // 1/2Mg2+ 镁离子
    public BigDecimal getMgInitA() { return mgInitA; }
    public void setMgInitA(BigDecimal mgInitA) { this.mgInitA = mgInitA; }
    public BigDecimal getMgFinalA() { return mgFinalA; }
    public void setMgFinalA(BigDecimal mgFinalA) { this.mgFinalA = mgFinalA; }
    public BigDecimal getMgInitB() { return mgInitB; }
    public void setMgInitB(BigDecimal mgInitB) { this.mgInitB = mgInitB; }
    public BigDecimal getMgFinalB() { return mgFinalB; }
    public void setMgFinalB(BigDecimal mgFinalB) { this.mgFinalB = mgFinalB; }
    public BigDecimal getMgBlankInit() { return mgBlankInit; }
    public void setMgBlankInit(BigDecimal mgBlankInit) { this.mgBlankInit = mgBlankInit; }
    public BigDecimal getMgBlankFinal() { return mgBlankFinal; }
    public void setMgBlankFinal(BigDecimal mgBlankFinal) { this.mgBlankFinal = mgBlankFinal; }
    public BigDecimal getMgMolar() { return mgMolar; }
    public void setMgMolar(BigDecimal mgMolar) { this.mgMolar = mgMolar; }
    public String getMgEquiv() { return mgEquiv; }
    public void setMgEquiv(String mgEquiv) { this.mgEquiv = mgEquiv; }

    // 1/2SO42- 硫酸根
    public BigDecimal getSo4InitA() { return so4InitA; }
    public void setSo4InitA(BigDecimal so4InitA) { this.so4InitA = so4InitA; }
    public BigDecimal getSo4FinalA() { return so4FinalA; }
    public void setSo4FinalA(BigDecimal so4FinalA) { this.so4FinalA = so4FinalA; }
    public BigDecimal getSo4InitB() { return so4InitB; }
    public void setSo4InitB(BigDecimal so4InitB) { this.so4InitB = so4InitB; }
    public BigDecimal getSo4FinalB() { return so4FinalB; }
    public void setSo4FinalB(BigDecimal so4FinalB) { this.so4FinalB = so4FinalB; }
    public BigDecimal getSo4BlankInit() { return so4BlankInit; }
    public void setSo4BlankInit(BigDecimal so4BlankInit) { this.so4BlankInit = so4BlankInit; }
    public BigDecimal getSo4BlankFinal() { return so4BlankFinal; }
    public void setSo4BlankFinal(BigDecimal so4BlankFinal) { this.so4BlankFinal = so4BlankFinal; }
    public BigDecimal getSo4Molar() { return so4Molar; }
    public void setSo4Molar(BigDecimal so4Molar) { this.so4Molar = so4Molar; }
    public String getSo4Equiv() { return so4Equiv; }
    public void setSo4Equiv(String so4Equiv) { this.so4Equiv = so4Equiv; }

    // 1/2CO32- 碳酸根
    public BigDecimal getCo3InitA() { return co3InitA; }
    public void setCo3InitA(BigDecimal co3InitA) { this.co3InitA = co3InitA; }
    public BigDecimal getCo3FinalA() { return co3FinalA; }
    public void setCo3FinalA(BigDecimal co3FinalA) { this.co3FinalA = co3FinalA; }
    public BigDecimal getCo3InitB() { return co3InitB; }
    public void setCo3InitB(BigDecimal co3InitB) { this.co3InitB = co3InitB; }
    public BigDecimal getCo3FinalB() { return co3FinalB; }
    public void setCo3FinalB(BigDecimal co3FinalB) { this.co3FinalB = co3FinalB; }
    public BigDecimal getCo3BlankInit() { return co3BlankInit; }
    public void setCo3BlankInit(BigDecimal co3BlankInit) { this.co3BlankInit = co3BlankInit; }
    public BigDecimal getCo3BlankFinal() { return co3BlankFinal; }
    public void setCo3BlankFinal(BigDecimal co3BlankFinal) { this.co3BlankFinal = co3BlankFinal; }
    public BigDecimal getCo3Molar() { return co3Molar; }
    public void setCo3Molar(BigDecimal co3Molar) { this.co3Molar = co3Molar; }
    public String getCo3Equiv() { return co3Equiv; }
    public void setCo3Equiv(String co3Equiv) { this.co3Equiv = co3Equiv; }

    // 离子结果值 - CO32-
    public BigDecimal getCo3MmolKg() { return co3MmolKg; }
    public void setCo3MmolKg(BigDecimal co3MmolKg) { this.co3MmolKg = co3MmolKg; }
    public BigDecimal getCo3Percent() { return co3Percent; }
    public void setCo3Percent(BigDecimal co3Percent) { this.co3Percent = co3Percent; }
    public BigDecimal getCo3MgKg() { return co3MgKg; }
    public void setCo3MgKg(BigDecimal co3MgKg) { this.co3MgKg = co3MgKg; }
    // 离子结果值 - HCO3-
    public BigDecimal getHco3MmolKg() { return hco3MmolKg; }
    public void setHco3MmolKg(BigDecimal hco3MmolKg) { this.hco3MmolKg = hco3MmolKg; }
    public BigDecimal getHco3Percent() { return hco3Percent; }
    public void setHco3Percent(BigDecimal hco3Percent) { this.hco3Percent = hco3Percent; }
    public BigDecimal getHco3MgKg() { return hco3MgKg; }
    public void setHco3MgKg(BigDecimal hco3MgKg) { this.hco3MgKg = hco3MgKg; }
    // 离子结果值 - Cl-
    public BigDecimal getClMmolKg() { return clMmolKg; }
    public void setClMmolKg(BigDecimal clMmolKg) { this.clMmolKg = clMmolKg; }
    public BigDecimal getClPercent() { return clPercent; }
    public void setClPercent(BigDecimal clPercent) { this.clPercent = clPercent; }
    public BigDecimal getClMgKg() { return clMgKg; }
    public void setClMgKg(BigDecimal clMgKg) { this.clMgKg = clMgKg; }
    // 离子结果值 - SO42-
    public BigDecimal getSo4MmolKg() { return so4MmolKg; }
    public void setSo4MmolKg(BigDecimal so4MmolKg) { this.so4MmolKg = so4MmolKg; }
    public BigDecimal getSo4Percent() { return so4Percent; }
    public void setSo4Percent(BigDecimal so4Percent) { this.so4Percent = so4Percent; }
    public BigDecimal getSo4MgKg() { return so4MgKg; }
    public void setSo4MgKg(BigDecimal so4MgKg) { this.so4MgKg = so4MgKg; }
    // 离子结果值 - Ca2+
    public BigDecimal getCaMmolKg() { return caMmolKg; }
    public void setCaMmolKg(BigDecimal caMmolKg) { this.caMmolKg = caMmolKg; }
    public BigDecimal getCaPercent() { return caPercent; }
    public void setCaPercent(BigDecimal caPercent) { this.caPercent = caPercent; }
    public BigDecimal getCaMgKg() { return caMgKg; }
    public void setCaMgKg(BigDecimal caMgKg) { this.caMgKg = caMgKg; }
    // 离子结果值 - Mg2+
    public BigDecimal getMgMmolKg() { return mgMmolKg; }
    public void setMgMmolKg(BigDecimal mgMmolKg) { this.mgMmolKg = mgMmolKg; }
    public BigDecimal getMgPercent() { return mgPercent; }
    public void setMgPercent(BigDecimal mgPercent) { this.mgPercent = mgPercent; }
    public BigDecimal getMgMgKg() { return mgMgKg; }
    public void setMgMgKg(BigDecimal mgMgKg) { this.mgMgKg = mgMgKg; }

    // 试验信息
    public Long getTesterId() { return testerId; }
    public void setTesterId(Long testerId) { this.testerId = testerId; }

    public String getTesterName() { return testerName; }
    public void setTesterName(String testerName) { this.testerName = testerName; }

    public Long getReviewerId() { return reviewerId; }
    public void setReviewerId(Long reviewerId) { this.reviewerId = reviewerId; }

    public String getReviewerName() { return reviewerName; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }

    public Date getTestDate() { return testDate; }
    public void setTestDate(Date testDate) { this.testDate = testDate; }

    public String getDelFlag() { return delFlag; }
    public void setDelFlag(String delFlag) { this.delFlag = delFlag; }
}
