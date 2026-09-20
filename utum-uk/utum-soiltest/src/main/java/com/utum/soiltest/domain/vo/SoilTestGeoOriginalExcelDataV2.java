package com.utum.soiltest.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 土工试验原始数据 Excel 读取实体 - 模版2专用
 * 按列索引映射，从第5行开始读取数据
 * 模版2共51列，比模版1多14列
 * 
 * @author viewer
 * @date 2026-01-30
 */
@Data
public class SoilTestGeoOriginalExcelDataV2 {

    /** 室内编号 - 列0 */
    @ExcelProperty(index = 0)
    private String labNo;

    /** 土样编号 - 列1 */
    @ExcelProperty(index = 1)
    private String sampleNo;

    /** 土层编号 - 列2 */
    @ExcelProperty(index = 2)
    private String layerNo;

    /** 钻孔编号 - 列3 */
    @ExcelProperty(index = 3)
    private String drillHoleNo;

    /** 取土深度(m) - 列4 */
    @ExcelProperty(index = 4)
    private String depth;

    /** 含水率(%) - 列5 */
    @ExcelProperty(index = 5)
    private String waterContent;

    /** 土粒比重 Gs - 列6 */
    @ExcelProperty(index = 6)
    private String specificGravity;

    /** 湿密度(g/cm3) - 列7 */
    @ExcelProperty(index = 7)
    private String naturalDensity;

    /** 干密度(g/cm3) - 列8 */
    @ExcelProperty(index = 8)
    private String dryDensity;

    /** 饱和度(%) - 列9 */
    @ExcelProperty(index = 9)
    private String saturation;

    /** 孔隙比 - 列10 */
    @ExcelProperty(index = 10)
    private String voidRatio;

    /** 液限(%) - 列11 */
    @ExcelProperty(index = 11)
    private String liquidLimit;

    /** 塑限(%) - 列12 */
    @ExcelProperty(index = 12)
    private String plasticLimit;

    /** 塑性指数 - 列13 */
    @ExcelProperty(index = 13)
    private String plasticityIndex;

    /** 液性指数 - 列14 */
    @ExcelProperty(index = 14)
    private String liquidityIndex;

    /** 剪切试验方法 - 列15 */
    @ExcelProperty(index = 15)
    private String shearMethod;

    /** 凝聚力(kPa) - 列16 */
    @ExcelProperty(index = 16)
    private String cohesionC;

    /** 内摩擦角(度) - 列17 */
    @ExcelProperty(index = 17)
    private String internalFrictionAngle;

    // ==================== 模版2新增字段 (列18-22) ====================
    
    /** 三轴UU凝聚力Cu(kPa) - 列18 */
    @ExcelProperty(index = 18)
    private String triaxialUuCohesionCu;

    /** 三轴UU内摩擦角Φu(度) - 列19 */
    @ExcelProperty(index = 19)
    private String triaxialUuFrictionAngle;

    /** 无侧限抗压强度(原状)qu(kPa) - 列20 */
    @ExcelProperty(index = 20)
    private String unconfinedStrengthUndisturbed;

    /** 无侧限抗压强度(重塑)qu'(kPa) - 列21 */
    @ExcelProperty(index = 21)
    private String unconfinedStrengthRemolded;

    /** 灵敏度St - 列22 */
    @ExcelProperty(index = 22)
    private String sensitivitySt;

    // ==================== 原有字段位置后移 (列23-35) ====================

    /** 固结系数100kPa - 列23 */
    @ExcelProperty(index = 23)
    private String cv100;

    /** 固结系数200kPa - 列24 */
    @ExcelProperty(index = 24)
    private String cv200;

    /** 压缩系数 a1-2(MPa-1) - 列25 */
    @ExcelProperty(index = 25)
    private String compressibilityCoeffA12;

    /** 压缩模量 Es1-2(MPa) - 列26 */
    @ExcelProperty(index = 26)
    private String compressionModulusEs12;

    /** 先期固结压力 Pc(kPa) - 列27 */
    @ExcelProperty(index = 27)
    private String preConsolidationPressure;

    /** 压缩指数Cc - 列28 */
    @ExcelProperty(index = 28)
    private String compressionIndexCc;

    /** 回弹指数Cs - 列29 */
    @ExcelProperty(index = 29)
    private String swellingIndexCs;

    /** 砾粒 >2mm (%) - 列30 */
    @ExcelProperty(index = 30)
    private String particleGravel;

    /** 粗砂 0.5-2mm (%) - 列31 */
    @ExcelProperty(index = 31)
    private String particleSandCoarse;

    /** 中砂 0.25-0.5mm (%) - 列32 */
    @ExcelProperty(index = 32)
    private String particleSandMedium;

    /** 细砂 0.075-0.25mm (%) - 列33 */
    @ExcelProperty(index = 33)
    private String particleSandFine;

    /** 粉粒 0.005-0.075mm (%) - 列34 */
    @ExcelProperty(index = 34)
    private String particleSilt;

    /** 粘粒 <0.005mm (%) - 列35 */
    @ExcelProperty(index = 35)
    private String particleClay;

    // ==================== 模版2新增字段 (列36-44) ====================

    /** 有效粒径d10(mm) - 列36 */
    @ExcelProperty(index = 36)
    private String effectiveDiameterD10;

    /** 平均粒径d50(mm) - 列37 */
    @ExcelProperty(index = 37)
    private String averageDiameterD50;

    /** 限制粒径d60(mm) - 列38 */
    @ExcelProperty(index = 38)
    private String limitingDiameterD60;

    /** 不均匀系数Cu - 列39 */
    @ExcelProperty(index = 39)
    private String uniformityCoeffCu;

    /** 曲率系数Cc - 列40 */
    @ExcelProperty(index = 40)
    private String curvatureCoeffCc;

    /** 休止角(风干)αc(度) - 列41 */
    @ExcelProperty(index = 41)
    private String angleOfReposeDry;

    /** 休止角(水下)αm(度) - 列42 */
    @ExcelProperty(index = 42)
    private String angleOfReposeWet;

    /** 自由膨胀率δef(%) - 列43 */
    @ExcelProperty(index = 43)
    private String freeSwellingRatio;

    /** 渗透系数(固结荷重50kPa)(10^-7 cm/s) - 列44 */
    @ExcelProperty(index = 44)
    private String permeabilityCoeff50kpa;

    // ==================== 原有字段位置后移 (列45-50) ====================

    /** 有机质含量(%) - 列45 */
    @ExcelProperty(index = 45)
    private String organicContent;

    /** pH值 - 列46 */
    @ExcelProperty(index = 46)
    private String phValue;

    /** 状态或密度 - 列47 */
    @ExcelProperty(index = 47)
    private String soilState;

    /** 土样分类与定名 - 列48 */
    @ExcelProperty(index = 48)
    private String soilClassification;

    /** 土样颜色 - 列49 */
    @ExcelProperty(index = 49)
    private String soilColor;

    /** 土样描述说明 - 列50 */
    @ExcelProperty(index = 50)
    private String soilDescription;
}
