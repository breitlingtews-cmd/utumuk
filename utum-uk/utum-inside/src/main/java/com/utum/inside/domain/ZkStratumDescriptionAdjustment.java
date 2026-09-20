package com.utum.inside.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.borehole.domain.annotation.Uk2LiZhengColumn;
import com.utum.common.annotation.Excel;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 地层描述对象 zk_stratum_description
 *
 * @author cq
 * @date 2024-04-22
 */
@Data
public class ZkStratumDescriptionAdjustment {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 所属钻孔id
     */
//    @Excel(name = "所属钻孔id")
    @NotNull(message = "所属钻孔id不能为空")
    private String boreholeId;


    /**
     * 标准层id
     */
    private String standardStratumId;

    /**
     * 地层编号
     */
    @Excel(name = "地层编号")
    @NotNull(message = "地层编号不能为空")
    @Uk2LiZhengColumn(index = 4, value = "程序处理-主层编号...", needProgram = true)
    private String stratumCode;

    /**
     * 地层类型
     */
    @Excel(name = "地层类型")
    @NotNull(message = "地层类型不能为空")
    private String stratumType;

    /**
     * 地层（土层岩层空洞覆盖物）名称
     */
    @Excel(name = "地层名称")
    @NotNull(message = "地层（土层岩层空洞覆盖物）名称不能为空")
    @Uk2LiZhengColumn(index = 1, value = "岩土名称")
    private String stratumName;

    /**
     * 层底（土层岩层空洞覆盖物）顶深
     */
    @Excel(name = "层顶顶深")
//    @NotNull
    @Uk2LiZhengColumn(index = 3, value = "程序计算-地层厚度", needProgram = true)
    private Double stratumTopDepth;

    /**
     * 层底（土层岩层空洞覆盖物）深度
     */
    @Excel(name = "层底深度")
    @NotNull(message = "层底（土层岩层空洞覆盖物）深度不能为空")
    @Uk2LiZhengColumn(index = 2, value = "层底深度")
    private Double stratumBottomDepth;

    /**
     * 颜色
     */
    @Excel(name = "颜色")
    @Uk2LiZhengColumn(index = 9, value = "颜色")
    private String stratumColor;

    /**
     * 状态
     */
    @Excel(name = "状态")
    private String stratumStatus;

    /**
     * 湿度
     */
    @Excel(name = "湿度")
    @Uk2LiZhengColumn(index = 11, value = "湿度")
    private String stratumHumidity;

    /**
     * 描述
     */
    @Excel(name = "描述")
    @Uk2LiZhengColumn(index = 22, value = "描述")
    private String description;

    /**
     * 是否变层;1代表是 0 代表否
     */
    @Excel(name = "是否变层", readConverterExp = "0=否,1=是")
    @NotNull
    private Integer stratumIsChange;

    /**
     * 风化程度
     */
    @Excel(name = "风化程度")
    @Uk2LiZhengColumn(index = 15, value = "风化程度")
    private String weatheringDegree;

    /**
     * 完整程度
     */
    @Excel(name = "完整程度")
    @Uk2LiZhengColumn(index = 23, value = "完整程度")
    private String completeness;

    /**
     * 坚硬程度
     */
    @Excel(name = "坚硬程度")
    @Uk2LiZhengColumn(index = 24, value = "坚硬程度")
    private String hardness;

    /**
     * RQD
     */
    @Excel(name = "RQD")
    private String rockRqd;

    /**
     * 岩心采取率
     */
//    @Excel(name = "岩心采取率")
    private String recoveryRatio;

    /**
     * 填充物状态
     */
//    @Excel(name = "填充物状态")
    private String fillingStatus;

    /**
     * 填充物描述
     */
//    @Excel(name = "填充物描述")
    private String fillerDescription;

    /**
     * 填充物名称
     */
//    @Excel(name = "填充物名称")
    private String fillerName;

    /**
     * 地层描述照片
     */
//    @Excel(name = "地层描述照片")
    private String imageUrl;

    /**
     * 地质时代
     */
//    @Excel(name = "地质时代")
    @Uk2LiZhengColumn(index = 7, value = "地质时代")
    private String geologicalEra;

    /**
     * 地质成因
     */
//    @Excel(name = "地质成因")
    @Uk2LiZhengColumn(index = 8, value = "地质成因")
    private String geologicalOrigin;

    /**
     * 密实度
     */
//    @Excel(name = "密实度")
    @Uk2LiZhengColumn(index = 10, value = "密实度")
    private String density;

    /**
     * 可塑性
     */
//    @Excel(name = "可塑性")
    @Uk2LiZhengColumn(index = 12, value = "可塑性")
    private String plasticity;

    /**
     * 浑圆度
     */
//    @Excel(name = "浑圆度")
    @Uk2LiZhengColumn(index = 13, value = "浑圆度")
    private String roundness;

    /**
     * 均匀性
     */
//    @Excel(name = "均匀性")
    @Uk2LiZhengColumn(index = 14, value = "均匀性")
    private String uniformity;

    /**
     * 岩层倾向
     */
//    @Excel(name = "岩层倾向")
    @Uk2LiZhengColumn(index = 16, value = "岩层倾向")
    private String layerDipDirection;

    /**
     * 岩层倾角
     */
//    @Excel(name = "岩层倾角")
    @Uk2LiZhengColumn(index = 17, value = "岩层倾角")
    private String layerDipAngle;

    /**
     * 矿物成分
     */
//    @Excel(name = "矿物成分")
    @Uk2LiZhengColumn(index = 18, value = "矿物成分")
    private String mineralComposition;

    /**
     * 结构构造
     */
//    @Excel(name = "结构构造")
    @Uk2LiZhengColumn(index = 19, value = "结构构造")
    private String structuralFormation;

    /**
     * 包含物
     */
//    @Excel(name = "包含物 ")
    @Uk2LiZhengColumn(index = 20, value = "包含物")
    private String inclusions;

    /**
     * 气味
     */
//    @Excel(name = "气味")
    @Uk2LiZhengColumn(index = 21, value = "结构构造")
    private String odor;

    /**
     * 破碎程度
     */
//    @Excel(name = "破碎程度")
    @Uk2LiZhengColumn(index = 25, value = "结构构造")
    private String degreeOfFragmentation;

    /**
     * 节理发育
     */
//    @Excel(name = "节理发育")
    @Uk2LiZhengColumn(index = 26, value = "结构构造")
    private String jointDevelopment;

    /**
     * 节理间距
     */
//    @Excel(name = "节理间距")
    @Uk2LiZhengColumn(index = 27, value = "结构构造")
    private String jointSpacing;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // 新增字段
    private Integer isMerged; // 是否被合并
    private Integer isFromMerge; // 是否通过合并而来
    private String mergeSourceIds; // 从哪些 ID 合并而来
}
