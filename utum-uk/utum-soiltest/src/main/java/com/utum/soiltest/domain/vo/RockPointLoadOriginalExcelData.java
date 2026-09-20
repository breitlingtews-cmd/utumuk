package com.utum.soiltest.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 岩石点载荷试验原始数据 Excel 读取实体
 * 
 * @author viewer
 * @date 2025-12-16
 */
@Data
public class RockPointLoadOriginalExcelData {

    /** 试样编号 - 列0 */
    @ExcelProperty(index = 0)
    private String sampleNo;

    /** 钻孔编号 - 列1 */
    @ExcelProperty(index = 1)
    private String drillHoleNo;

    /** 取样深度(m) - 列2 */
    @ExcelProperty(index = 2)
    private String sampleDepth;

    /** 野外定名 - 列3 */
    @ExcelProperty(index = 3)
    private String fieldName;

    /** 岩石颜色 - 列4 */
    @ExcelProperty(index = 4)
    private String rockColor;

    /** 试验类别 - 列5 */
    @ExcelProperty(index = 5)
    private String testType;

    /** 试验状态 - 列6 */
    @ExcelProperty(index = 6)
    private String testState;

    /** 破坏面高度(mm) - 列7 */
    @ExcelProperty(index = 7)
    private String failureHeight;

    /** 破坏面宽度(mm) - 列8 */
    @ExcelProperty(index = 8)
    private String failureWidth;

    /** 质量(g) - 列9 */
    @ExcelProperty(index = 9)
    private String mass;

    /** De(mm) - 列10 */
    @ExcelProperty(index = 10)
    private String de;

    /** 破坏荷载P(kN) - 列11 */
    @ExcelProperty(index = 11)
    private String failureLoad;

    /** 未修正点荷载强度IS(MPa) - 列12 */
    @ExcelProperty(index = 12)
    private String uncorrectedStrength;

    /** 点荷载强度指数IS(50)(MPa) - 列13 */
    @ExcelProperty(index = 13)
    private String pointLoadIndex;

    /** 各向异性指数Ia(50) - 列14 */
    @ExcelProperty(index = 14)
    private String anisotropyIndex;

    /** 单轴抗压强度(MPa) - 列15 */
    @ExcelProperty(index = 15)
    private String uniaxialStrength;
}
