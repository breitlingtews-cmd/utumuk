package com.utum.borehole.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.borehole.domain.annotation.Uk2LiZhengColumn;
import com.utum.borehole.domain.annotation.Uk2LiZhengDTColumn;
import lombok.Data;
import com.utum.common.annotation.Excel;


import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 原位实验对象 zk_insitu_test
 *
 * @author cq
 * @date 2024-04-22
 */
@Data
public class ZkInsituTest {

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
     * 实验类型
     */
    @Excel(name = "实验类型")
    @NotNull(message = "实验类型不能为空")
    @Uk2LiZhengColumn(index = 2, value = "标贯类型",needProgram = true)
    @Uk2LiZhengDTColumn(index = 2, value = "动探类型", needProgram = true)
    private String testType;

    /**
     * 实验顶深
     */
    @Excel(name = "实验顶深")
    @NotNull(message = "实验顶深不能为空")
    @Uk2LiZhengColumn(index = 1, value = "试验点的顶点深度",needProgram = true)
    @Uk2LiZhengDTColumn(index = 10, value = "试验点的顶深度")
    private Double topDepth;

    /**
     * 底深
     */
    @Excel(name = "底深")
    @NotNull(message = "底深不能为空")
    @Uk2LiZhengColumn(index = 5, value = "贯入深度", needProgram = true)
    @Uk2LiZhengDTColumn(index = 1, value = "试验点的底深度")
    private Double bottomDepth;

    /**
     * 实验击数
     */
    @Excel(name = "实验击数")
    @NotNull(message = "实验击数不能为空")
    @Uk2LiZhengColumn(index = 6, value = "一阵击数")
    @Uk2LiZhengDTColumn(index = 5, value = "一阵击数")
    private String blowCount;

    /**
     * 总击数
     */
    @Excel(name = "总击数")
    @NotNull(message = "总击数不能为空")
    @Uk2LiZhengColumn(index = 7, value = "标贯击数")
    @Uk2LiZhengDTColumn(index = 6, value = "动探击数")
    private Integer totalBlowCount;

    /**
     * 总杆长
     */
    @Excel(name = "总杆长")
    @NotNull(message = "总杆长不能为空")
    //标贯杆长 在4的位置  动探 杆长在3的位置
    @Uk2LiZhengColumn(index = 4, value = "杆长",needProgram = true)
    @Uk2LiZhengDTColumn(index = 3, value = "杆长",needProgram = true)
    private Double rodLength;

    /**
     * 照片
     */
//    @Excel(name = "照片")
    private String imageUrl;

    /**
     * 特征值-标贯
     */
//    @Excel(name = "特征值-标贯")
    @Uk2LiZhengColumn(index = 3, value = "特征值",needProgram = true)
    @Uk2LiZhengDTColumn(index = 8, value = "特征值")
    private String characteristicValue;

    /**
     * 一阵击数的长度-标贯
     */
//    @Excel(name = "一阵击数的长度-标贯")
    private Double burstLength;

    /**
     * 标贯修正系数（中间结果）-标贯
     */
//    @Excel(name = "标贯修正系数（中间结果）-标贯")
    @Uk2LiZhengColumn(index = 8, value = "标贯修正系数")
    private String standardPenetrationCorrectionFactor;

    /**
     * 试验段长度-动探 动探下，必须输入，否则 使用默认30cm
     */
//    @Excel(name = "试验段长度-动探")
    @Uk2LiZhengDTColumn(index = 4, value = "试验段长度",needProgram = true)
    private Double testSegmentLength;

    /**
     * 贯入度-动探
     */
//    @Excel(name = "贯入度-动探")
//    @Uk2LiZhengDTColumn(index = 6, value = "贯入度")
    private String penetrationDepth;

    /**
     * 一阵击数-公共
     */
//    @Excel(name = "一阵击数-公共")
//    @Uk2LiZhengColumn(index = 6, value = "一阵击数")
//    @Uk2LiZhengDTColumn(index = 5, value = "一阵击数")
    private Integer burstHit;

    /**
     * 修正后的击数-公共
     */
//    @Excel(name = "修正后的击数-公共")
    @Uk2LiZhengColumn(index = 9, value = "修正后的击数")
    @Uk2LiZhengDTColumn(index = 7, value = "修正后的击数")
    private Integer correctedHit;

    /**
     * 修正否-公共
     */
//    @Excel(name = "修正否-公共")
    @Uk2LiZhengColumn(index = 10, value = "修正否")
    private Integer isCorrected;

    /**
     * 参与否-公共
     */
//    @Excel(name = "参与否-公共")
    @Uk2LiZhengColumn(index = 11, value = "参与否",needProgram = true)
    @Uk2LiZhengDTColumn(index = 9, value = "参与否",needProgram = true)
    private Integer isParticipated;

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
}
