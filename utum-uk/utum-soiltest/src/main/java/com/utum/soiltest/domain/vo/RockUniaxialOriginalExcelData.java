package com.utum.soiltest.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 岩石单轴抗压试验原始数据 Excel 读取实体
 * 按列索引映射
 * 
 * @author viewer
 * @date 2025-12-16
 */
@Data
public class RockUniaxialOriginalExcelData {

    /** 试样编号 - 列0 */
    @ExcelProperty(index = 0)
    private String sampleNo;

    /** 野外编号 - 列1 */
    @ExcelProperty(index = 1)
    private String fieldNo;

    /** 取样深度(m) - 列2 */
    @ExcelProperty(index = 2)
    private String sampleDepth;

    /** 野外定名 - 列3 */
    @ExcelProperty(index = 3)
    private String fieldName;

    /** 岩石颜色 - 列4 */
    @ExcelProperty(index = 4)
    private String rockColor;

    /** 质量1(g) - 列5 */
    @ExcelProperty(index = 5)
    private String mass1;

    /** 质量2(g) - 列6 */
    @ExcelProperty(index = 6)
    private String mass2;

    /** 质量3(g) - 列7 */
    @ExcelProperty(index = 7)
    private String mass3;

    /** 高1(mm) - 列8 */
    @ExcelProperty(index = 8)
    private String height1;

    /** 高2(mm) - 列9 */
    @ExcelProperty(index = 9)
    private String height2;

    /** 高3(mm) - 列10 */
    @ExcelProperty(index = 10)
    private String height3;

    /** 直径1(mm) - 列11 */
    @ExcelProperty(index = 11)
    private String diameter1;

    /** 直径2(mm) - 列12 */
    @ExcelProperty(index = 12)
    private String diameter2;

    /** 直径3(mm) - 列13 */
    @ExcelProperty(index = 13)
    private String diameter3;

    /** 天然密度(g/cm³) - 列17 */
    @ExcelProperty(index = 17)
    private String naturalDensity;

    /** 烘干密度(g/cm³) - 列18 */
    @ExcelProperty(index = 18)
    private String driedDensity;

    /** 饱和密度(g/cm³) - 列19 */
    @ExcelProperty(index = 19)
    private String saturatedDensity;

    /** 高径比1 - 列20 */
    @ExcelProperty(index = 20)
    private String heightDiameterRatio1;

    /** 高径比2 - 列21 */
    @ExcelProperty(index = 21)
    private String heightDiameterRatio2;

    /** 高径比3 - 列22 */
    @ExcelProperty(index = 22)
    private String heightDiameterRatio3;

    /** 极限荷载1(kN) - 列23 */
    @ExcelProperty(index = 23)
    private String failureLoad1;

    /** 极限荷载2(kN) - 列24 */
    @ExcelProperty(index = 24)
    private String failureLoad2;

    /** 极限荷载3(kN) - 列25 */
    @ExcelProperty(index = 25)
    private String failureLoad3;

    /** 天然抗压强度1(MPa) - 列26 */
    @ExcelProperty(index = 26)
    private String naturalStrength1;

    /** 天然抗压强度2(MPa) - 列27 */
    @ExcelProperty(index = 27)
    private String naturalStrength2;

    /** 天然抗压强度3(MPa) - 列28 */
    @ExcelProperty(index = 28)
    private String naturalStrength3;

    /** 天然换算强度1(MPa) - 列29 */
    @ExcelProperty(index = 29)
    private String naturalConvertedStrength1;

    /** 天然换算强度2(MPa) - 列30 */
    @ExcelProperty(index = 30)
    private String naturalConvertedStrength2;

    /** 天然换算强度3(MPa) - 列31 */
    @ExcelProperty(index = 31)
    private String naturalConvertedStrength3;

    /** 天然平均强度(MPa) - 列32 */
    @ExcelProperty(index = 32)
    private String naturalAvgStrength;

    /** 风干抗压强度1(MPa) - 列33 */
    @ExcelProperty(index = 33)
    private String driedStrength1;

    /** 风干抗压强度2(MPa) - 列34 */
    @ExcelProperty(index = 34)
    private String driedStrength2;

    /** 风干抗压强度3(MPa) - 列35 */
    @ExcelProperty(index = 35)
    private String driedStrength3;

    /** 风干换算强度1(MPa) - 列36 */
    @ExcelProperty(index = 36)
    private String driedConvertedStrength1;

    /** 风干换算强度2(MPa) - 列37 */
    @ExcelProperty(index = 37)
    private String driedConvertedStrength2;

    /** 风干换算强度3(MPa) - 列38 */
    @ExcelProperty(index = 38)
    private String driedConvertedStrength3;

    /** 风干平均强度(MPa) - 列39 */
    @ExcelProperty(index = 39)
    private String driedAvgStrength;

    /** 饱和抗压强度1(MPa) - 列40 */
    @ExcelProperty(index = 40)
    private String saturatedStrength1;

    /** 饱和抗压强度2(MPa) - 列41 */
    @ExcelProperty(index = 41)
    private String saturatedStrength2;

    /** 饱和抗压强度3(MPa) - 列42 */
    @ExcelProperty(index = 42)
    private String saturatedStrength3;

    /** 饱和换算强度1(MPa) - 列43 */
    @ExcelProperty(index = 43)
    private String saturatedConvertedStrength1;

    /** 饱和换算强度2(MPa) - 列44 */
    @ExcelProperty(index = 44)
    private String saturatedConvertedStrength2;

    /** 饱和换算强度3(MPa) - 列45 */
    @ExcelProperty(index = 45)
    private String saturatedConvertedStrength3;

    /** 饱和平均强度(MPa) - 列46 */
    @ExcelProperty(index = 46)
    private String saturatedAvgStrength;

    /** 备注 - 列47 */
    @ExcelProperty(index = 47)
    private String remark;
}
