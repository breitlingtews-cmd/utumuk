package com.utum.borehole.domain;

import java.time.LocalDateTime;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.borehole.domain.annotation.Uk2LiZhengColumn;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;

/**
 * 地下水记录对象 zk_water_level
 *
 * @author gjh
 * @date 2024-04-23
 */
@Data
public class ZkWaterLevel {
    /**
     * 主键id
     */
    private String id;

    /**
     * 所属开孔钻孔id
     */
    @NotNull(message = "钻孔编号不能为空")
//    @Excel(name = "钻孔编号")
    private String boreholeId;

    /**
     * 地下水类型
     */
    @Excel(name = "地下水类型")
    @Uk2LiZhengColumn(index = 2, needProgram = true, value = "地下水类型(1上层滞水2潜水3承压水)")
    private String groundwaterType;

    /**
     * 地下水温
     */
    @Excel(name = "地下水温")
    @Uk2LiZhengColumn(index = 3, value = "地下水温")
    private Double groundwaterTemperature;

    /**
     * 初见水位
     */
    @Excel(name = "初见水位")
    @Uk2LiZhengColumn(index = 6, value = "初见水位深度(m)")
    private Double firstWaterLevel;

    /**
     * 稳定水位
     */
    @Excel(name = "稳定水位")
    @Uk2LiZhengColumn(index = 4, value = "稳定水位深度（m）")
    private Double stableWaterLevel;

    /**
     * 初见水位记录时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "初见水位记录时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Uk2LiZhengColumn(index = 7, needProgram = true, value = "初见水位测试日期", needHandleDate = true)
    private LocalDateTime firstWaterTime;

    /**
     * 稳定水位记录时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "稳定水位记录时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Uk2LiZhengColumn(index = 5, needProgram = true, value = "稳定水位测试日期", needHandleDate = true)
    private LocalDateTime stableWaterTime;

    /**
     * 创建时间
     */
    @NotNull(message = "创建时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
//    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
//    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Uk2LiZhengColumn(index = 8, value = "参与否",needProgram = true)
    @TableField(exist = false)
    private Integer isParticipated;


}
