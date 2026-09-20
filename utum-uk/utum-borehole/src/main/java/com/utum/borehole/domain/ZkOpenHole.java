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
 * 钻孔开孔对象 zk_open_hole
 *
 * @author cq
 * @date 2024-04-22
 */
@Data
public class ZkOpenHole {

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
     * 钻机id
     */
//    @Excel(name = "钻机id")
    @NotNull(message = "钻机id不能为空")
    private String rigId;

    /**
     * 钻机编号
     */
    @Excel(name = "钻机编号")
//    @NotNull
    private String rigCode;

    /**
     * 钻机机长
     */
    @Excel(name = "钻机机长")
    private String rigCaptain;

    /**
     * 钻孔是否偏移;0代表否 1代表是
     */
    @Excel(name = "钻孔是否偏移", readConverterExp = "0=否,1=是")
    @NotNull(message = "钻孔是否偏移不能为空")
    private Integer isDeviation;

    /**
     * 偏移方位
     */
    @Excel(name = "偏移方位")
//    @Uk2LiZhengColumn(index = 5, value = "偏移量")
    private String deviationAzimuth;

    /**
     * 偏移距离
     */
    @Excel(name = "偏移距离")
    private String deviationDistance;

    /**
     * 是否有地下障碍物;0代表否 1代表是
     */
    @Excel(name = "是否有地下障碍物", readConverterExp = "0=否,1=是")
    @NotNull(message = "是否有地下障碍物不能为空")
    private Integer isHinder;

    /**
     * 障碍物描述
     */
    @Excel(name = "障碍物描述")
    private String barrierDescription;

    /**
     * 现场图片
     */
//    @Excel(name = "现场图片")
    private String imageUrl;

    /**
     * 开孔人
     */
    @Excel(name = "开孔人")
    @NotNull(message = "开孔人不能为空")
    private String openHoleUser;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    @TableField(fill = FieldFill.INSERT)
    @Uk2LiZhengColumn(index = 10, value = "勘探开始日期", needProgram = true, needHandleDate = true)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

}
