package com.utum.soiltest.domain;

import java.math.BigDecimal;
import com.utum.common.annotation.Excel;
import com.utum.common.core.domain.BaseEntity;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 土工试验数据表-原始记录对象 uk_project_soil_test_geo_original
 * 
 * @author viewer
 * @date 2025-12-15
 */
@Data
public class UkProjectSoilTestGeoOriginal extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 项目ID */
    @Excel(name = "项目ID")
    private String projectId;

    /** 关联委托ID */
    private String entrustId;

    /** 室内编号 */
    @Excel(name = "室内编号")
    private String labNo;

    /** 土样编号 */
    @Excel(name = "土样编号")
    private String sampleNo;

    /** 土层编号 */
    @Excel(name = "土层编号")
    private String layerNo;

    /** 钻孔编号 */
    @Excel(name = "钻孔编号")
    private String drillHoleNo;

    /** 取土深度(m) */
    @Excel(name = "取土深度(m)")
    private String depth;

    /** 含水率(%) */
    @Excel(name = "含水率(%)")
    private BigDecimal waterContent;

    /** 土粒比重 Gs */
    @Excel(name = "土粒比重 Gs")
    private BigDecimal specificGravity;

    /** 湿密度(g/cm3) */
    @Excel(name = "湿密度(g/cm3)")
    private BigDecimal naturalDensity;

    /** 干密度(g/cm3) */
    @Excel(name = "干密度(g/cm3)")
    private BigDecimal dryDensity;

    /** 饱和度(%) */
    @Excel(name = "饱和度(%)")
    private BigDecimal saturation;

    /** 孔隙比 */
    @Excel(name = "孔隙比")
    private BigDecimal voidRatio;

    /** 液限(%) */
    @Excel(name = "液限(%)")
    private BigDecimal liquidLimit;

    /** 塑限(%) */
    @Excel(name = "塑限(%)")
    private BigDecimal plasticLimit;

    /** 塑性指数 */
    @Excel(name = "塑性指数")
    private BigDecimal plasticityIndex;

    /** 液性指数 */
    @Excel(name = "液性指数")
    private BigDecimal liquidityIndex;

    /** 剪切试验方法 */
    @Excel(name = "剪切试验方法")
    private String shearMethod;

    /** 凝聚力(kPa) */
    @Excel(name = "凝聚力(kPa)")
    private BigDecimal cohesionC;

    /** 内摩擦角(度) */
    @Excel(name = "内摩擦角(度)")
    private BigDecimal internalFrictionAngle;

    /** 固结系数100kPa (时间平方/min) */
    @Excel(name = "固结系数100kPa")
    private BigDecimal cv100;

    /** 固结系数200kPa (时间平方/min) */
    @Excel(name = "固结系数200kPa")
    private BigDecimal cv200;

    /** 压缩模量 Es1-2(MPa) */
    @Excel(name = "压缩模量 Es1-2(MPa)")
    private BigDecimal compressionModulusEs12;

    /** 压缩系数 a1-2(MPa-1) */
    @Excel(name = "压缩系数 a1-2(MPa-1)")
    private BigDecimal compressibilityCoeffA12;

    /** 先期固结压力 Pc(kPa) */
    @Excel(name = "先期固结压力 Pc(kPa)")
    private BigDecimal preConsolidationPressure;

    /** 压缩指数Cc */
    @Excel(name = "压缩指数Cc")
    private BigDecimal compressionIndexCc;

    /** 回弹指数Cs */
    @Excel(name = "回弹指数Cs")
    private BigDecimal swellingIndexCs;

    /** 砾粒 >2mm (%) */
    @Excel(name = "砾粒 >2mm (%)")
    private BigDecimal particleGravel;

    /** 粗砂 0.5-2mm (%) */
    @Excel(name = "粗砂 0.5-2mm (%)")
    private BigDecimal particleSandCoarse;

    /** 中砂 0.25-0.5mm (%) */
    @Excel(name = "中砂 0.25-0.5mm (%)")
    private BigDecimal particleSandMedium;

    /** 细砂 0.075-0.25mm (%) */
    @Excel(name = "细砂 0.075-0.25mm (%)")
    private BigDecimal particleSandFine;

    /** 粉粒 0.005-0.075mm (%) */
    @Excel(name = "粉粒 0.005-0.075mm (%)")
    private BigDecimal particleSilt;

    /** 粘粒 <0.005mm (%) */
    @Excel(name = "粘粒 <0.005mm (%)")
    private BigDecimal particleClay;

    /** 有机质含量(%) */
    @Excel(name = "有机质含量(%)")
    private BigDecimal organicContent;

    /** pH值 */
    @Excel(name = "pH值")
    private BigDecimal phValue;

    /** 土样分类与定名 */
    @Excel(name = "土样分类与定名")
    private String soilClassification;

    /** 状态或密度 */
    @Excel(name = "状态或密度")
    private String soilState;

    /** 土样颜色 */
    @Excel(name = "土样颜色")
    private String soilColor;

    /** 土样描述说明 */
    @Excel(name = "土样描述说明")
    private String soilDescription;

    // ==================== 模版2新增字段 ====================
    
    /** 三轴试验方法：UU不固结不排水、CU固结不排水、CD固结排水 */
    @Excel(name = "三轴试验方法")
    private String triaxialTestMethod;

    /** 三轴UU凝聚力Cu (kPa) */
    @Excel(name = "三轴UU凝聚力Cu")
    private BigDecimal triaxialUuCohesionCu;

    /** 三轴UU内摩擦角Φu (度) */
    @Excel(name = "三轴UU内摩擦角Φu")
    private BigDecimal triaxialUuFrictionAngle;

    /** 无侧限抗压强度(原状)qu (kPa) */
    @Excel(name = "无侧限抗压强度(原状)qu")
    private BigDecimal unconfinedStrengthUndisturbed;

    /** 无侧限抗压强度(重塑)qu' (kPa) */
    @Excel(name = "无侧限抗压强度(重塑)qu'")
    private BigDecimal unconfinedStrengthRemolded;

    /** 灵敏度St */
    @Excel(name = "灵敏度St")
    private BigDecimal sensitivitySt;

    /** 有效粒径d10 (mm) */
    @Excel(name = "有效粒径d10")
    private BigDecimal effectiveDiameterD10;

    /** 平均粒径d50 (mm) */
    @Excel(name = "平均粒径d50")
    private BigDecimal averageDiameterD50;

    /** 限制粒径d60 (mm) */
    @Excel(name = "限制粒径d60")
    private BigDecimal limitingDiameterD60;

    /** 不均匀系数Cu */
    @Excel(name = "不均匀系数Cu")
    private BigDecimal uniformityCoeffCu;

    /** 曲率系数Cc */
    @Excel(name = "曲率系数Cc")
    private BigDecimal curvatureCoeffCc;

    /** 休止角(风干)αc (度) */
    @Excel(name = "休止角(风干)")
    private BigDecimal angleOfReposeDry;

    /** 休止角(水下)αm (度) */
    @Excel(name = "休止角(水下)")
    private BigDecimal angleOfReposeWet;

    /** 自由膨胀率δef (%) */
    @Excel(name = "自由膨胀率δef")
    private BigDecimal freeSwellingRatio;

    /** 渗透系数(固结荷重50kPa) (10^-7 cm/s) */
    @Excel(name = "渗透系数(50kPa)")
    private BigDecimal permeabilityCoeff50kpa;

    /** 数据模版类型：1=模版1(土工成果表模版.xlsx)，2=模版2(土工成果表模版-2.xlsx) */
    private Integer templateType;

    /** 排序序号（原表行号，用于保持导入顺序） */
    private Integer sortOrder;

    /** 创建者 */
    @Excel(name = "创建者")
    private String creator;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("projectId", getProjectId())
            .append("labNo", getLabNo())
            .append("sampleNo", getSampleNo())
            .append("layerNo", getLayerNo())
            .append("drillHoleNo", getDrillHoleNo())
            .append("depth", getDepth())
            .append("waterContent", getWaterContent())
            .append("specificGravity", getSpecificGravity())
            .append("naturalDensity", getNaturalDensity())
            .append("dryDensity", getDryDensity())
            .append("saturation", getSaturation())
            .append("voidRatio", getVoidRatio())
            .append("liquidLimit", getLiquidLimit())
            .append("plasticLimit", getPlasticLimit())
            .append("plasticityIndex", getPlasticityIndex())
            .append("liquidityIndex", getLiquidityIndex())
            .append("shearMethod", getShearMethod())
            .append("cohesionC", getCohesionC())
            .append("internalFrictionAngle", getInternalFrictionAngle())
            .append("compressionModulusEs12", getCompressionModulusEs12())
            .append("compressibilityCoeffA12", getCompressibilityCoeffA12())
            .append("preConsolidationPressure", getPreConsolidationPressure())
            .append("compressionIndexCc", getCompressionIndexCc())
            .append("swellingIndexCs", getSwellingIndexCs())
            .append("particleGravel", getParticleGravel())
            .append("particleSandCoarse", getParticleSandCoarse())
            .append("particleSandMedium", getParticleSandMedium())
            .append("particleSandFine", getParticleSandFine())
            .append("particleSilt", getParticleSilt())
            .append("particleClay", getParticleClay())
            .append("organicContent", getOrganicContent())
            .append("phValue", getPhValue())
            .append("soilClassification", getSoilClassification())
            .append("soilState", getSoilState())
            .append("soilColor", getSoilColor())
            .append("soilDescription", getSoilDescription())
            .append("triaxialTestMethod", getTriaxialTestMethod())
            .append("creator", getCreator())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
