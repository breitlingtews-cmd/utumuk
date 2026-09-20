package com.utum.borehole.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.borehole.domain.annotation.Uk2LiZhengColumn;
import lombok.Data;
import com.utum.common.annotation.Excel;


import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 取样记录对象 zk_sampling
 *
 * @author cq
 * @date 2024-04-22
 */
@Data
public class ZkSampling {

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
     * 取样类型
     */
    @Excel(name = "取样类型")
    @NotNull(message = "取样类型不能为空")
    private String samplingType;

    /**
     * 取样编号
     */
    @Excel(name = "取样编号")
    @NotNull(message = "取样编号不能为空")
    @Uk2LiZhengColumn(index = 1, value = "取样编号")
    private String samplingCode;

    @Uk2LiZhengColumn(index = 2, value = "所在地层")
    @TableField(exist = false )
    private String  stratumCode;

    /**
     * 实验顶深
     */
    @Excel(name = "实验顶深")
    @NotNull(message = "实验顶深不能为空")
    @Uk2LiZhengColumn(index = 3, value = "取样深度")
    private Double topDepth;

    /**
     * 底深
     */
    @Excel(name = "底深")
    @NotNull(message = "底深不能为空")
    private Double bottomDepth;

    /**
     * 实际取样日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime samplingTime;

    @Uk2LiZhengColumn(index = 4, value = "取样长度",needProgram = true)
    @TableField(exist = false )
    private Double samplingLength;

    /**
     * 取土类型
     */
    @Excel(name = "取土类型")
    @Uk2LiZhengColumn(index = 5, value = "取样类型", needProgram = true)
    private String soilSampleType;

    /**
     * 取水类型
     */
    @Excel(name = "取水类型")
    private String waterSampleType;

    /**
     * 地层名称
     */
    @Excel(name = "地层名称")
    private String stratumName;

    /**
     * 地层描述
     */
    @Excel(name = "地层描述")
    private String description;

    /**
     * 样品二维码
     */
//    @Excel(name = "样品二维码")
    private String sampleRqCode;

    /**
     * 取样工具
     */
    @Excel(name = "取样工具")
    private String samplingTool;

    /**
     * 取样照片
     */
//    @Excel(name = "取样照片")
    private String imageUrl;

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
