package com.utum.soiltest.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 土工试验原始数据 Excel 读取实体
 * 按列索引映射，从第5行开始读取数据
 * 
 * @author viewer
 * @date 2025-12-16
 */
@Data
public class SoilTestGeoOriginalExcelData {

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

    /** 固结系数100kPa - 列18 */
    @ExcelProperty(index = 18)
    private String cv100;

    /** 固结系数200kPa - 列19 */
    @ExcelProperty(index = 19)
    private String cv200;

    /** 压缩系数 a1-2(MPa-1) - 列20 */
    @ExcelProperty(index = 20)
    private String compressibilityCoeffA12;

    /** 压缩模量 Es1-2(MPa) - 列21 */
    @ExcelProperty(index = 21)
    private String compressionModulusEs12;

    /** 先期固结压力 Pc(kPa) - 列22 */
    @ExcelProperty(index = 22)
    private String preConsolidationPressure;

    /** 压缩指数Cc - 列23 */
    @ExcelProperty(index = 23)
    private String compressionIndexCc;

    /** 回弹指数Cs - 列24 */
    @ExcelProperty(index = 24)
    private String swellingIndexCs;

    /** 砾粒 >2mm (%) - 列25 */
    @ExcelProperty(index = 25)
    private String particleGravel;

    /** 粗砂 0.5-2mm (%) - 列26 */
    @ExcelProperty(index = 26)
    private String particleSandCoarse;

    /** 中砂 0.25-0.5mm (%) - 列27 */
    @ExcelProperty(index = 27)
    private String particleSandMedium;

    /** 细砂 0.075-0.25mm (%) - 列28 */
    @ExcelProperty(index = 28)
    private String particleSandFine;

    /** 粉粒 0.005-0.075mm (%) - 列29 */
    @ExcelProperty(index = 29)
    private String particleSilt;

    /** 粘粒 <0.005mm (%) - 列30 */
    @ExcelProperty(index = 30)
    private String particleClay;

    /** 有机质含量(%) - 列31 */
    @ExcelProperty(index = 31)
    private String organicContent;

    /** pH值 - 列32 */
    @ExcelProperty(index = 32)
    private String phValue;

    /** 状态或密度 - 列33 */
    @ExcelProperty(index = 33)
    private String soilState;

    /** 土样分类与定名 - 列34 */
    @ExcelProperty(index = 34)
    private String soilClassification;

    /** 土样颜色 - 列35 */
    @ExcelProperty(index = 35)
    private String soilColor;

    /** 土样描述说明 - 列36 */
    @ExcelProperty(index = 36)
    private String soilDescription;
}
