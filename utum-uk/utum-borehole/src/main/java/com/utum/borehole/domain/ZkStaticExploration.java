package com.utum.borehole.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 静探数据对象 zk_static_exploration
 * 
 * @author gjh
 * @date 2024-04-23
 */
@Data
public class ZkStaticExploration
{
    /** 主键id */
    private String id;

    /** 所属开孔钻孔id */
    @NotNull(message = "所属开孔钻孔id不能为空")
    @Excel(name = "所属开孔钻孔id")
    private String boreholeId;

    /** 实验类型 */
    @Excel(name = "实验类型")
    private String testType;

    /** 单位深度 */
    @Excel(name = "单位深度")
    private Double degreeDepth;

    /** 文件类型 */
    @Excel(name = "文件类型")
    private String fileType;

    /** 推头阻力 */
    @Excel(name = "推头阻力")
    private String pusherResistance;

    /** 侧壁摩阻力 */
    @Excel(name = "侧壁摩阻力")
    private String sidewallFriction;

    /** 比贯入阻力 */
    @Excel(name = "比贯入阻力")
    private String penetrationResistance;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
