package com.utum.soiltest.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.common.core.domain.BaseEntity;

/**
 * 水腐蚀性试验过程数据对象 geo_water_corrosion_process
 * 
 * @author utum
 * @date 2025-12-29
 */
public class GeoWaterCorrosionProcess extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 主键ID(UUID) */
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

    // ===== 样品稀释倍数（PH除外） =====
    private BigDecimal hco3PhenolDilutionFactor;
    private BigDecimal hco3MethylDilutionFactor;
    private BigDecimal co2FreeDilutionFactor;
    private BigDecimal clDilutionFactor;
    private BigDecimal totalAlkaliDilutionFactor;
    private BigDecimal caDilutionFactor;
    private BigDecimal mgDilutionFactor;
    private BigDecimal so4DilutionFactor;
    private BigDecimal co2CorrDilutionFactor;
    private BigDecimal nh4DilutionFactor;
    private BigDecimal ohDilutionFactor;
    private BigDecimal co3DilutionFactor;

    // ===== PH =====
    /** PH温度(℃) */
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
    private BigDecimal hco3PhenolDiffVAvg;

    // ===== HCO3甲基橙 =====
    private BigDecimal hco3MethylInitA;
    private BigDecimal hco3MethylFinalA;
    private BigDecimal hco3MethylInitB;
    private BigDecimal hco3MethylFinalB;
    private BigDecimal hco3MethylBlankInit;
    private BigDecimal hco3MethylBlankFinal;
    private BigDecimal hco3MethylMolar;
    private String hco3MethylEquiv;
    private BigDecimal hco3MethylDiffVAvg;

    // ===== CO2游离 =====
    private BigDecimal co2FreeInitA;
    private BigDecimal co2FreeFinalA;
    private BigDecimal co2FreeInitB;
    private BigDecimal co2FreeFinalB;
    private BigDecimal co2FreeBlankInit;
    private BigDecimal co2FreeBlankFinal;
    private BigDecimal co2FreeMolar;
    private String co2FreeEquiv;
    private BigDecimal co2FreeDiffVAvg;

    // ===== Cl-氯离子 =====
    private BigDecimal clInitA;
    private BigDecimal clFinalA;
    private BigDecimal clInitB;
    private BigDecimal clFinalB;
    private BigDecimal clBlankInit;
    private BigDecimal clBlankFinal;
    private BigDecimal clMolar;
    private String clEquiv;
    private BigDecimal clDiffVAvg;

    // ===== 1/2总碱 =====
    private BigDecimal totalAlkaliInitA;
    private BigDecimal totalAlkaliFinalA;
    private BigDecimal totalAlkaliInitB;
    private BigDecimal totalAlkaliFinalB;
    private BigDecimal totalAlkaliBlankInit;
    private BigDecimal totalAlkaliBlankFinal;
    private BigDecimal totalAlkaliMolar;
    private String totalAlkaliEquiv;
    private BigDecimal totalAlkaliDiffVAvg;

    // ===== 1/2Ca2+ 钙离子 =====
    private BigDecimal caInitA;
    private BigDecimal caFinalA;
    private BigDecimal caInitB;
    private BigDecimal caFinalB;
    private BigDecimal caBlankInit;
    private BigDecimal caBlankFinal;
    private BigDecimal caMolar;
    private String caEquiv;
    private BigDecimal caDiffVAvg;

    // ===== 1/2Mg2+ 镁离子 =====
    private BigDecimal mgInitA;
    private BigDecimal mgFinalA;
    private BigDecimal mgInitB;
    private BigDecimal mgFinalB;
    private BigDecimal mgBlankInit;
    private BigDecimal mgBlankFinal;
    private BigDecimal mgMolar;
    private String mgEquiv;
    private BigDecimal mgDiffVAvg;

    // ===== 1/2SO42- 硫酸根 =====
    private BigDecimal so4InitA;
    private BigDecimal so4FinalA;
    private BigDecimal so4InitB;
    private BigDecimal so4FinalB;
    private BigDecimal so4BlankInit;
    private BigDecimal so4BlankFinal;
    private BigDecimal so4Molar;
    private String so4Equiv;
    private BigDecimal so4DiffVAvg;

    // ===== CO2侵蚀 =====
    private BigDecimal co2CorrInitA;
    private BigDecimal co2CorrFinalA;
    private BigDecimal co2CorrInitB;
    private BigDecimal co2CorrFinalB;
    private BigDecimal co2CorrBlankInit;
    private BigDecimal co2CorrBlankFinal;
    private BigDecimal co2CorrMolar;
    private String co2CorrEquiv;
    private BigDecimal co2CorrDiffVAvg;

    // ===== OH- 氢氧根 =====
    private BigDecimal ohInitA;
    private BigDecimal ohFinalA;
    private BigDecimal ohInitB;
    private BigDecimal ohFinalB;
    private BigDecimal ohBlankInit;
    private BigDecimal ohBlankFinal;
    private BigDecimal ohMolar;
    private String ohEquiv;
    /** OH- 差量V平均（手动录入） */
    private BigDecimal ohDiffVAvg;

    // ===== 1/2CO32- 碳酸根 =====
    private BigDecimal co3InitA;
    private BigDecimal co3FinalA;
    private BigDecimal co3InitB;
    private BigDecimal co3FinalB;
    private BigDecimal co3BlankInit;
    private BigDecimal co3BlankFinal;
    private BigDecimal co3Molar;
    private String co3Equiv;
    /** 1/2CO32- 差量V平均（手动录入） */
    private BigDecimal co3DiffVAvg;

    // ===== NH4+ 铵离子 =====
    private BigDecimal nh4Absorbance;
    private BigDecimal nh4Content;
    private BigDecimal nh4BlankInit;
    private BigDecimal nh4BlankFinal;
    private BigDecimal nh4Molar;
    private String nh4Equiv;

    // ===== 计算字段 - 含量(mg/L)、摩尔含量(mmol/L) 和 硬度ρ(CaCO₃) =====
    // HCO3酚酞
    private BigDecimal hco3PhenolEquivCalculate;
    private BigDecimal hco3PhenolMolarCalculate;
    private BigDecimal hco3PhenolHardnessCalculate;
    // HCO3甲基橙
    private BigDecimal hco3MethylEquivCalculate;
    private BigDecimal hco3MethylMolarCalculate;
    private BigDecimal hco3MethylHardnessCalculate;
    // CO2游离
    private BigDecimal co2FreeEquivCalculate;
    private BigDecimal co2FreeMolarCalculate;
    private BigDecimal co2FreeHardnessCalculate;
    // Cl-氯离子
    private BigDecimal clEquivCalculate;
    private BigDecimal clMolarCalculate;
    private BigDecimal clHardnessCalculate;
    // 1/2总碱
    private BigDecimal totalAlkaliEquivCalculate;
    private BigDecimal totalAlkaliMolarCalculate;
    private BigDecimal totalAlkaliHardnessCalculate;
    // 1/2Ca2+钙离子
    private BigDecimal caEquivCalculate;
    private BigDecimal caMolarCalculate;
    private BigDecimal caHardnessCalculate;
    // 1/2Mg2+镁离子
    private BigDecimal mgEquivCalculate;
    private BigDecimal mgMolarCalculate;
    private BigDecimal mgHardnessCalculate;
    // 1/2SO42-硫酸根
    private BigDecimal so4EquivCalculate;
    private BigDecimal so4MolarCalculate;
    private BigDecimal so4HardnessCalculate;
    // CO2侵蚀
    private BigDecimal co2CorrEquivCalculate;
    private BigDecimal co2CorrMolarCalculate;
    private BigDecimal co2CorrHardnessCalculate;
    // OH-氢氧根
    private BigDecimal ohEquivCalculate;
    private BigDecimal ohMolarCalculate;
    private BigDecimal ohHardnessCalculate;
    // 1/2CO32-碳酸根
    private BigDecimal co3EquivCalculate;
    private BigDecimal co3MolarCalculate;
    private BigDecimal co3HardnessCalculate;
    // NH4+铵离子
    private BigDecimal nh4EquivCalculate;
    private BigDecimal nh4MolarCalculate;
    private BigDecimal nh4HardnessCalculate;

    /** 腐蚀性评价结果 */
    private String corrosionEvaluation;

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
    public BigDecimal getCo2FreeDilutionFactor() { return co2FreeDilutionFactor; }
    public void setCo2FreeDilutionFactor(BigDecimal value) { this.co2FreeDilutionFactor = value; }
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
    public BigDecimal getCo2CorrDilutionFactor() { return co2CorrDilutionFactor; }
    public void setCo2CorrDilutionFactor(BigDecimal value) { this.co2CorrDilutionFactor = value; }
    public BigDecimal getNh4DilutionFactor() { return nh4DilutionFactor; }
    public void setNh4DilutionFactor(BigDecimal value) { this.nh4DilutionFactor = value; }
    public BigDecimal getOhDilutionFactor() { return ohDilutionFactor; }
    public void setOhDilutionFactor(BigDecimal value) { this.ohDilutionFactor = value; }
    public BigDecimal getCo3DilutionFactor() { return co3DilutionFactor; }
    public void setCo3DilutionFactor(BigDecimal value) { this.co3DilutionFactor = value; }

    public BigDecimal getPhTemperature() { return phTemperature; }
    public void setPhTemperature(BigDecimal phTemperature) { this.phTemperature = phTemperature; }

    public BigDecimal getPhValue() { return phValue; }
    public void setPhValue(BigDecimal phValue) { this.phValue = phValue; }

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
    public BigDecimal getHco3PhenolDiffVAvg() { return hco3PhenolDiffVAvg; }
    public void setHco3PhenolDiffVAvg(BigDecimal hco3PhenolDiffVAvg) { this.hco3PhenolDiffVAvg = hco3PhenolDiffVAvg; }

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
    public BigDecimal getHco3MethylDiffVAvg() { return hco3MethylDiffVAvg; }
    public void setHco3MethylDiffVAvg(BigDecimal hco3MethylDiffVAvg) { this.hco3MethylDiffVAvg = hco3MethylDiffVAvg; }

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
    public BigDecimal getCo2FreeDiffVAvg() { return co2FreeDiffVAvg; }
    public void setCo2FreeDiffVAvg(BigDecimal co2FreeDiffVAvg) { this.co2FreeDiffVAvg = co2FreeDiffVAvg; }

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
    public BigDecimal getClDiffVAvg() { return clDiffVAvg; }
    public void setClDiffVAvg(BigDecimal clDiffVAvg) { this.clDiffVAvg = clDiffVAvg; }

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
    public BigDecimal getTotalAlkaliDiffVAvg() { return totalAlkaliDiffVAvg; }
    public void setTotalAlkaliDiffVAvg(BigDecimal totalAlkaliDiffVAvg) { this.totalAlkaliDiffVAvg = totalAlkaliDiffVAvg; }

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
    public BigDecimal getCaDiffVAvg() { return caDiffVAvg; }
    public void setCaDiffVAvg(BigDecimal caDiffVAvg) { this.caDiffVAvg = caDiffVAvg; }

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
    public BigDecimal getMgDiffVAvg() { return mgDiffVAvg; }
    public void setMgDiffVAvg(BigDecimal mgDiffVAvg) { this.mgDiffVAvg = mgDiffVAvg; }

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
    public BigDecimal getSo4DiffVAvg() { return so4DiffVAvg; }
    public void setSo4DiffVAvg(BigDecimal so4DiffVAvg) { this.so4DiffVAvg = so4DiffVAvg; }

    public BigDecimal getCo2CorrInitA() { return co2CorrInitA; }
    public void setCo2CorrInitA(BigDecimal co2CorrInitA) { this.co2CorrInitA = co2CorrInitA; }
    public BigDecimal getCo2CorrFinalA() { return co2CorrFinalA; }
    public void setCo2CorrFinalA(BigDecimal co2CorrFinalA) { this.co2CorrFinalA = co2CorrFinalA; }
    public BigDecimal getCo2CorrInitB() { return co2CorrInitB; }
    public void setCo2CorrInitB(BigDecimal co2CorrInitB) { this.co2CorrInitB = co2CorrInitB; }
    public BigDecimal getCo2CorrFinalB() { return co2CorrFinalB; }
    public void setCo2CorrFinalB(BigDecimal co2CorrFinalB) { this.co2CorrFinalB = co2CorrFinalB; }
    public BigDecimal getCo2CorrBlankInit() { return co2CorrBlankInit; }
    public void setCo2CorrBlankInit(BigDecimal co2CorrBlankInit) { this.co2CorrBlankInit = co2CorrBlankInit; }
    public BigDecimal getCo2CorrBlankFinal() { return co2CorrBlankFinal; }
    public void setCo2CorrBlankFinal(BigDecimal co2CorrBlankFinal) { this.co2CorrBlankFinal = co2CorrBlankFinal; }
    public BigDecimal getCo2CorrMolar() { return co2CorrMolar; }
    public void setCo2CorrMolar(BigDecimal co2CorrMolar) { this.co2CorrMolar = co2CorrMolar; }
    public String getCo2CorrEquiv() { return co2CorrEquiv; }
    public void setCo2CorrEquiv(String co2CorrEquiv) { this.co2CorrEquiv = co2CorrEquiv; }
    public BigDecimal getCo2CorrDiffVAvg() { return co2CorrDiffVAvg; }
    public void setCo2CorrDiffVAvg(BigDecimal co2CorrDiffVAvg) { this.co2CorrDiffVAvg = co2CorrDiffVAvg; }

    public BigDecimal getOhInitA() { return ohInitA; }
    public void setOhInitA(BigDecimal ohInitA) { this.ohInitA = ohInitA; }
    public BigDecimal getOhFinalA() { return ohFinalA; }
    public void setOhFinalA(BigDecimal ohFinalA) { this.ohFinalA = ohFinalA; }
    public BigDecimal getOhInitB() { return ohInitB; }
    public void setOhInitB(BigDecimal ohInitB) { this.ohInitB = ohInitB; }
    public BigDecimal getOhFinalB() { return ohFinalB; }
    public void setOhFinalB(BigDecimal ohFinalB) { this.ohFinalB = ohFinalB; }
    public BigDecimal getOhBlankInit() { return ohBlankInit; }
    public void setOhBlankInit(BigDecimal ohBlankInit) { this.ohBlankInit = ohBlankInit; }
    public BigDecimal getOhBlankFinal() { return ohBlankFinal; }
    public void setOhBlankFinal(BigDecimal ohBlankFinal) { this.ohBlankFinal = ohBlankFinal; }
    public BigDecimal getOhMolar() { return ohMolar; }
    public void setOhMolar(BigDecimal ohMolar) { this.ohMolar = ohMolar; }
    public String getOhEquiv() { return ohEquiv; }
    public void setOhEquiv(String ohEquiv) { this.ohEquiv = ohEquiv; }
    public BigDecimal getOhDiffVAvg() { return ohDiffVAvg; }
    public void setOhDiffVAvg(BigDecimal ohDiffVAvg) { this.ohDiffVAvg = ohDiffVAvg; }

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
    public BigDecimal getCo3DiffVAvg() { return co3DiffVAvg; }
    public void setCo3DiffVAvg(BigDecimal co3DiffVAvg) { this.co3DiffVAvg = co3DiffVAvg; }

    public BigDecimal getNh4Absorbance() { return nh4Absorbance; }
    public void setNh4Absorbance(BigDecimal nh4Absorbance) { this.nh4Absorbance = nh4Absorbance; }
    public BigDecimal getNh4Content() { return nh4Content; }
    public void setNh4Content(BigDecimal nh4Content) { this.nh4Content = nh4Content; }
    public BigDecimal getNh4BlankInit() { return nh4BlankInit; }
    public void setNh4BlankInit(BigDecimal nh4BlankInit) { this.nh4BlankInit = nh4BlankInit; }
    public BigDecimal getNh4BlankFinal() { return nh4BlankFinal; }
    public void setNh4BlankFinal(BigDecimal nh4BlankFinal) { this.nh4BlankFinal = nh4BlankFinal; }
    public BigDecimal getNh4Molar() { return nh4Molar; }
    public void setNh4Molar(BigDecimal nh4Molar) { this.nh4Molar = nh4Molar; }
    public String getNh4Equiv() { return nh4Equiv; }
    public void setNh4Equiv(String nh4Equiv) { this.nh4Equiv = nh4Equiv; }

    // ===== 计算字段 Getters and Setters =====
    public BigDecimal getHco3PhenolEquivCalculate() { return hco3PhenolEquivCalculate; }
    public void setHco3PhenolEquivCalculate(BigDecimal hco3PhenolEquivCalculate) { this.hco3PhenolEquivCalculate = hco3PhenolEquivCalculate; }
    public BigDecimal getHco3PhenolMolarCalculate() { return hco3PhenolMolarCalculate; }
    public void setHco3PhenolMolarCalculate(BigDecimal hco3PhenolMolarCalculate) { this.hco3PhenolMolarCalculate = hco3PhenolMolarCalculate; }

    public BigDecimal getHco3MethylEquivCalculate() { return hco3MethylEquivCalculate; }
    public void setHco3MethylEquivCalculate(BigDecimal hco3MethylEquivCalculate) { this.hco3MethylEquivCalculate = hco3MethylEquivCalculate; }
    public BigDecimal getHco3MethylMolarCalculate() { return hco3MethylMolarCalculate; }
    public void setHco3MethylMolarCalculate(BigDecimal hco3MethylMolarCalculate) { this.hco3MethylMolarCalculate = hco3MethylMolarCalculate; }

    public BigDecimal getCo2FreeEquivCalculate() { return co2FreeEquivCalculate; }
    public void setCo2FreeEquivCalculate(BigDecimal co2FreeEquivCalculate) { this.co2FreeEquivCalculate = co2FreeEquivCalculate; }
    public BigDecimal getCo2FreeMolarCalculate() { return co2FreeMolarCalculate; }
    public void setCo2FreeMolarCalculate(BigDecimal co2FreeMolarCalculate) { this.co2FreeMolarCalculate = co2FreeMolarCalculate; }

    public BigDecimal getClEquivCalculate() { return clEquivCalculate; }
    public void setClEquivCalculate(BigDecimal clEquivCalculate) { this.clEquivCalculate = clEquivCalculate; }
    public BigDecimal getClMolarCalculate() { return clMolarCalculate; }
    public void setClMolarCalculate(BigDecimal clMolarCalculate) { this.clMolarCalculate = clMolarCalculate; }

    public BigDecimal getTotalAlkaliEquivCalculate() { return totalAlkaliEquivCalculate; }
    public void setTotalAlkaliEquivCalculate(BigDecimal totalAlkaliEquivCalculate) { this.totalAlkaliEquivCalculate = totalAlkaliEquivCalculate; }
    public BigDecimal getTotalAlkaliMolarCalculate() { return totalAlkaliMolarCalculate; }
    public void setTotalAlkaliMolarCalculate(BigDecimal totalAlkaliMolarCalculate) { this.totalAlkaliMolarCalculate = totalAlkaliMolarCalculate; }

    public BigDecimal getCaEquivCalculate() { return caEquivCalculate; }
    public void setCaEquivCalculate(BigDecimal caEquivCalculate) { this.caEquivCalculate = caEquivCalculate; }
    public BigDecimal getCaMolarCalculate() { return caMolarCalculate; }
    public void setCaMolarCalculate(BigDecimal caMolarCalculate) { this.caMolarCalculate = caMolarCalculate; }

    public BigDecimal getMgEquivCalculate() { return mgEquivCalculate; }
    public void setMgEquivCalculate(BigDecimal mgEquivCalculate) { this.mgEquivCalculate = mgEquivCalculate; }
    public BigDecimal getMgMolarCalculate() { return mgMolarCalculate; }
    public void setMgMolarCalculate(BigDecimal mgMolarCalculate) { this.mgMolarCalculate = mgMolarCalculate; }

    public BigDecimal getSo4EquivCalculate() { return so4EquivCalculate; }
    public void setSo4EquivCalculate(BigDecimal so4EquivCalculate) { this.so4EquivCalculate = so4EquivCalculate; }
    public BigDecimal getSo4MolarCalculate() { return so4MolarCalculate; }
    public void setSo4MolarCalculate(BigDecimal so4MolarCalculate) { this.so4MolarCalculate = so4MolarCalculate; }

    public BigDecimal getCo2CorrEquivCalculate() { return co2CorrEquivCalculate; }
    public void setCo2CorrEquivCalculate(BigDecimal co2CorrEquivCalculate) { this.co2CorrEquivCalculate = co2CorrEquivCalculate; }
    public BigDecimal getCo2CorrMolarCalculate() { return co2CorrMolarCalculate; }
    public void setCo2CorrMolarCalculate(BigDecimal co2CorrMolarCalculate) { this.co2CorrMolarCalculate = co2CorrMolarCalculate; }

    public BigDecimal getOhEquivCalculate() { return ohEquivCalculate; }
    public void setOhEquivCalculate(BigDecimal ohEquivCalculate) { this.ohEquivCalculate = ohEquivCalculate; }
    public BigDecimal getOhMolarCalculate() { return ohMolarCalculate; }
    public void setOhMolarCalculate(BigDecimal ohMolarCalculate) { this.ohMolarCalculate = ohMolarCalculate; }

    public BigDecimal getCo3EquivCalculate() { return co3EquivCalculate; }
    public void setCo3EquivCalculate(BigDecimal co3EquivCalculate) { this.co3EquivCalculate = co3EquivCalculate; }
    public BigDecimal getCo3MolarCalculate() { return co3MolarCalculate; }
    public void setCo3MolarCalculate(BigDecimal co3MolarCalculate) { this.co3MolarCalculate = co3MolarCalculate; }

    public BigDecimal getNh4EquivCalculate() { return nh4EquivCalculate; }
    public void setNh4EquivCalculate(BigDecimal nh4EquivCalculate) { this.nh4EquivCalculate = nh4EquivCalculate; }
    public BigDecimal getNh4MolarCalculate() { return nh4MolarCalculate; }
    public void setNh4MolarCalculate(BigDecimal nh4MolarCalculate) { this.nh4MolarCalculate = nh4MolarCalculate; }

    // ===== Hardness Calculate Getters and Setters =====
    public BigDecimal getHco3PhenolHardnessCalculate() { return hco3PhenolHardnessCalculate; }
    public void setHco3PhenolHardnessCalculate(BigDecimal hco3PhenolHardnessCalculate) { this.hco3PhenolHardnessCalculate = hco3PhenolHardnessCalculate; }
    public BigDecimal getHco3MethylHardnessCalculate() { return hco3MethylHardnessCalculate; }
    public void setHco3MethylHardnessCalculate(BigDecimal hco3MethylHardnessCalculate) { this.hco3MethylHardnessCalculate = hco3MethylHardnessCalculate; }
    public BigDecimal getCo2FreeHardnessCalculate() { return co2FreeHardnessCalculate; }
    public void setCo2FreeHardnessCalculate(BigDecimal co2FreeHardnessCalculate) { this.co2FreeHardnessCalculate = co2FreeHardnessCalculate; }
    public BigDecimal getClHardnessCalculate() { return clHardnessCalculate; }
    public void setClHardnessCalculate(BigDecimal clHardnessCalculate) { this.clHardnessCalculate = clHardnessCalculate; }
    public BigDecimal getTotalAlkaliHardnessCalculate() { return totalAlkaliHardnessCalculate; }
    public void setTotalAlkaliHardnessCalculate(BigDecimal totalAlkaliHardnessCalculate) { this.totalAlkaliHardnessCalculate = totalAlkaliHardnessCalculate; }
    public BigDecimal getCaHardnessCalculate() { return caHardnessCalculate; }
    public void setCaHardnessCalculate(BigDecimal caHardnessCalculate) { this.caHardnessCalculate = caHardnessCalculate; }
    public BigDecimal getMgHardnessCalculate() { return mgHardnessCalculate; }
    public void setMgHardnessCalculate(BigDecimal mgHardnessCalculate) { this.mgHardnessCalculate = mgHardnessCalculate; }
    public BigDecimal getSo4HardnessCalculate() { return so4HardnessCalculate; }
    public void setSo4HardnessCalculate(BigDecimal so4HardnessCalculate) { this.so4HardnessCalculate = so4HardnessCalculate; }
    public BigDecimal getCo2CorrHardnessCalculate() { return co2CorrHardnessCalculate; }
    public void setCo2CorrHardnessCalculate(BigDecimal co2CorrHardnessCalculate) { this.co2CorrHardnessCalculate = co2CorrHardnessCalculate; }
    public BigDecimal getOhHardnessCalculate() { return ohHardnessCalculate; }
    public void setOhHardnessCalculate(BigDecimal ohHardnessCalculate) { this.ohHardnessCalculate = ohHardnessCalculate; }
    public BigDecimal getCo3HardnessCalculate() { return co3HardnessCalculate; }
    public void setCo3HardnessCalculate(BigDecimal co3HardnessCalculate) { this.co3HardnessCalculate = co3HardnessCalculate; }
    public BigDecimal getNh4HardnessCalculate() { return nh4HardnessCalculate; }
    public void setNh4HardnessCalculate(BigDecimal nh4HardnessCalculate) { this.nh4HardnessCalculate = nh4HardnessCalculate; }

    public String getCorrosionEvaluation() { return corrosionEvaluation; }
    public void setCorrosionEvaluation(String corrosionEvaluation) { this.corrosionEvaluation = corrosionEvaluation; }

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
