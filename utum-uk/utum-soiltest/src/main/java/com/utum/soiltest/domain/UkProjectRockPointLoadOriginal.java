package com.utum.soiltest.domain;

import java.math.BigDecimal;
import com.utum.common.annotation.Excel;
import com.utum.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 岩石点载荷试验数据表-原始记录对象 uk_project_rock_point_load_original
 * 
 * @author viewer
 * @date 2025-12-16
 */
@Data
public class UkProjectRockPointLoadOriginal extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 项目ID */
    @Excel(name = "项目ID")
    private String projectId;

    /** 关联委托ID */
    private String entrustId;

    /** 接口组内序号（1-9），仅用于录入展示，不对应数据库字段 */
    private Integer pointNo;

    /** 试样编号 */
    @Excel(name = "试样编号")
    private String sampleNo;

    /** 钻孔编号 */
    @Excel(name = "钻孔编号")
    private String drillHoleNo;

    /** 取样深度(m) */
    @Excel(name = "取样深度(m)")
    private String sampleDepth;

    /** 野外定名(岩性) */
    @Excel(name = "野外定名")
    private String fieldName;

    /** 岩石颜色 */
    @Excel(name = "岩石颜色")
    private String rockColor;

    /** 风化程度 */
    @Excel(name = "风化程度")
    private String weatheringDegree;

    /** 试验类别(轴向、径向、不规则) */
    @Excel(name = "试验类别")
    private String testType;

    /** 试验状态 */
    @Excel(name = "试验状态")
    private String testState;

    /** 加载点高度(mm) */
    @Excel(name = "加载点高度(mm)")
    private BigDecimal loadingPointHeight;

    /** 试样长(mm) */
    @Excel(name = "试样长(mm)")
    private BigDecimal sampleLength;

    /** 试样宽(mm) */
    @Excel(name = "试样宽(mm)")
    private BigDecimal sampleWidth;

    /** 破坏面高度(mm) */
    @Excel(name = "破坏面高度(mm)")
    private BigDecimal failureHeight;

    /** 破坏面宽度(mm) */
    @Excel(name = "破坏面宽度(mm)")
    private BigDecimal failureWidth;

    /** 质量(g) */
    @Excel(name = "质量(g)")
    private BigDecimal mass;

    /** De等效直径(mm) */
    @Excel(name = "De(mm)")
    private BigDecimal de;

    /** 破坏荷载P(kN) */
    @Excel(name = "破坏荷载P(kN)")
    private BigDecimal failureLoad;

    /** 未修正点荷载强度IS(MPa) */
    @Excel(name = "未修正强度IS(MPa)")
    private BigDecimal uncorrectedStrength;

    /** 点荷载强度指数IS(50)(MPa) */
    @Excel(name = "IS(50)(MPa)")
    private BigDecimal pointLoadIndex;

    /** 各向异性指数Ia(50) */
    @Excel(name = "Ia(50)")
    private BigDecimal anisotropyIndex;

    /** 单轴抗压强度换算值(MPa) */
    @Excel(name = "单轴抗压强度(MPa)")
    private BigDecimal uniaxialStrength;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 排序序号（原表行号，用于保持导入顺序） */
    private Integer sortOrder;

    /** 创建者 */
    private String creator;
}
