package com.utum.soiltest.domain;

import java.math.BigDecimal;
import com.utum.common.annotation.Excel;
import com.utum.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 岩石单轴抗压试验数据表-原始记录对象 uk_project_rock_uniaxial_original
 * 
 * @author viewer
 * @date 2025-12-16
 */
@Data
public class UkProjectRockUniaxialOriginal extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 项目ID */
    @Excel(name = "项目ID")
    private String projectId;

    /** 关联委托ID */
    private String entrustId;

    /** 试样编号 */
    @Excel(name = "试样编号")
    private String sampleNo;

    /** 野外编号 */
    @Excel(name = "野外编号")
    private String fieldNo;

    /** 取样深度(m) */
    @Excel(name = "取样深度(m)")
    private String sampleDepth;

    /** 野外定名(岩性) */
    @Excel(name = "野外定名")
    private String fieldName;

    /** 岩石颜色 */
    @Excel(name = "岩石颜色")
    private String rockColor;

    /** 质量1(g) */
    @Excel(name = "质量1(g)")
    private BigDecimal mass1;

    /** 质量2(g) */
    @Excel(name = "质量2(g)")
    private BigDecimal mass2;

    /** 质量3(g) */
    @Excel(name = "质量3(g)")
    private BigDecimal mass3;

    /** 高1(mm) */
    @Excel(name = "高1(mm)")
    private BigDecimal height1;

    /** 高2(mm) */
    @Excel(name = "高2(mm)")
    private BigDecimal height2;

    /** 高3(mm) */
    @Excel(name = "高3(mm)")
    private BigDecimal height3;

    /** 直径1(mm) */
    @Excel(name = "直径1(mm)")
    private BigDecimal diameter1;

    /** 直径2(mm) */
    @Excel(name = "直径2(mm)")
    private BigDecimal diameter2;

    /** 直径3(mm) */
    @Excel(name = "直径3(mm)")
    private BigDecimal diameter3;

    /** 天然密度(g/cm³) */
    @Excel(name = "天然密度(g/cm³)")
    private BigDecimal naturalDensity;

    /** 烘干密度(g/cm³) */
    @Excel(name = "烘干密度(g/cm³)")
    private BigDecimal driedDensity;

    /** 饱和密度(g/cm³) */
    @Excel(name = "饱和密度(g/cm³)")
    private BigDecimal saturatedDensity;

    /** 高径比1 */
    @Excel(name = "高径比1")
    private BigDecimal heightDiameterRatio1;

    /** 高径比2 */
    @Excel(name = "高径比2")
    private BigDecimal heightDiameterRatio2;

    /** 高径比3 */
    @Excel(name = "高径比3")
    private BigDecimal heightDiameterRatio3;

    /** 极限荷载1(kN) */
    @Excel(name = "极限荷载1(kN)")
    private BigDecimal failureLoad1;

    /** 极限荷载2(kN) */
    @Excel(name = "极限荷载2(kN)")
    private BigDecimal failureLoad2;

    /** 极限荷载3(kN) */
    @Excel(name = "极限荷载3(kN)")
    private BigDecimal failureLoad3;

    /** 天然抗压强度1(MPa) */
    @Excel(name = "天然抗压强度1(MPa)")
    private BigDecimal naturalStrength1;

    /** 天然抗压强度2(MPa) */
    @Excel(name = "天然抗压强度2(MPa)")
    private BigDecimal naturalStrength2;

    /** 天然抗压强度3(MPa) */
    @Excel(name = "天然抗压强度3(MPa)")
    private BigDecimal naturalStrength3;

    /** 天然换算后单轴抗压强度1(MPa) */
    @Excel(name = "天然换算强度1(MPa)")
    private BigDecimal naturalConvertedStrength1;

    /** 天然换算后单轴抗压强度2(MPa) */
    @Excel(name = "天然换算强度2(MPa)")
    private BigDecimal naturalConvertedStrength2;

    /** 天然换算后单轴抗压强度3(MPa) */
    @Excel(name = "天然换算强度3(MPa)")
    private BigDecimal naturalConvertedStrength3;

    /** 天然平均强度(MPa) */
    @Excel(name = "天然平均强度(MPa)")
    private BigDecimal naturalAvgStrength;

    /** 风干抗压强度1(MPa) */
    @Excel(name = "风干抗压强度1(MPa)")
    private BigDecimal driedStrength1;

    /** 风干抗压强度2(MPa) */
    @Excel(name = "风干抗压强度2(MPa)")
    private BigDecimal driedStrength2;

    /** 风干抗压强度3(MPa) */
    @Excel(name = "风干抗压强度3(MPa)")
    private BigDecimal driedStrength3;

    /** 风干换算后单轴抗压强度1(MPa) */
    @Excel(name = "风干换算强度1(MPa)")
    private BigDecimal driedConvertedStrength1;

    /** 风干换算后单轴抗压强度2(MPa) */
    @Excel(name = "风干换算强度2(MPa)")
    private BigDecimal driedConvertedStrength2;

    /** 风干换算后单轴抗压强度3(MPa) */
    @Excel(name = "风干换算强度3(MPa)")
    private BigDecimal driedConvertedStrength3;

    /** 风干平均强度(MPa) */
    @Excel(name = "风干平均强度(MPa)")
    private BigDecimal driedAvgStrength;

    /** 饱和抗压强度1(MPa) */
    @Excel(name = "饱和抗压强度1(MPa)")
    private BigDecimal saturatedStrength1;

    /** 饱和抗压强度2(MPa) */
    @Excel(name = "饱和抗压强度2(MPa)")
    private BigDecimal saturatedStrength2;

    /** 饱和抗压强度3(MPa) */
    @Excel(name = "饱和抗压强度3(MPa)")
    private BigDecimal saturatedStrength3;

    /** 饱和换算后单轴抗压强度1(MPa) */
    @Excel(name = "饱和换算强度1(MPa)")
    private BigDecimal saturatedConvertedStrength1;

    /** 饱和换算后单轴抗压强度2(MPa) */
    @Excel(name = "饱和换算强度2(MPa)")
    private BigDecimal saturatedConvertedStrength2;

    /** 饱和换算后单轴抗压强度3(MPa) */
    @Excel(name = "饱和换算强度3(MPa)")
    private BigDecimal saturatedConvertedStrength3;

    /** 饱和平均强度(MPa) */
    @Excel(name = "饱和平均强度(MPa)")
    private BigDecimal saturatedAvgStrength;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 排序序号（原表行号，用于保持导入顺序） */
    private Integer sortOrder;

    /** 创建者 */
    private String creator;
}
