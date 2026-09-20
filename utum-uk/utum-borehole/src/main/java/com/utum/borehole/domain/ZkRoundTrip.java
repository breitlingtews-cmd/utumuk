package com.utum.borehole.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.utum.common.annotation.Excel;


import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 回次记录对象 zk_round_trip
 *
 * @author cq
 * @date 2024-04-22
 */
@Data
public class ZkRoundTrip {

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 所属钻孔id
     */
//    @Excel(name = "所属钻孔id")
    @NotNull(message = "钻孔id不能为空")
    private String boreholeId;

    /**
     * 工作类型
     */
    @Excel(name = "工作类型")
    @NotNull(message = "工作类型不能为空")
    private String roundTripType;

    /**
     * 起始深度
     */
    @Excel(name = "起始深度")
    @NotNull(message = "起始深度不能为空")
    private Double startDepth;

    /**
     * 终止深度
     */
    @Excel(name = "终止深度")
    @NotNull(message = "终止深度不能为空")
    private Double endingDepth;

    /**
     * 护壁方式
     */
    @Excel(name = "护壁方式")
    private String dadoType;

    /**
     * 钻进方式
     */
    @Excel(name = "钻进方式")
    private String drillingType;

    /**
     * 钻进情况记录
     */
    @Excel(name = "钻进情况记录")
    private String drillingDescription;

    /**
     * 钻杆长度
     */
    @Excel(name = "钻杆长度")
    private Double drillPipeLength;

    /**
     * 机上余尺
     */
    @Excel(name = "机上余尺")
    private String drillPiperRemainLength;

    /**
     * 钻具类型
     */
    @Excel(name = "钻具类型")
    private String drillingToolType;

    /**
     * 钻具直径，decimal -> varchar 因为可选择输入中带单位
     */
    @Excel(name = "钻具直径")
    private String drillingToolDiameter;

    /**
     * 钻具长度
     */
    @Excel(name = "钻具长度")
    private Double drillingToolLength;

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
