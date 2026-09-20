package com.utum.borehole.domain;

import java.time.LocalDateTime;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;

/**
 * 钻孔审查对象 zk_examine
 * 
 * @author gjh
 * @date 2024-04-23
 */
@Data
public class ZkExamine
{
    /** id */
    private String id;

    /** 关联的钻孔id(不是编号) */
    @NotNull(message = "钻孔ID不能为空")
    @Excel(name = "关联的钻孔id")
    private String boreholeId;

    /** 处理状态（0：未处理 1：通过 2：拒绝） */
    @Excel(name = "处理状态", readConverterExp = "0=：未处理,1=：通过,2=：拒绝")
    private Integer handleStatus;

    /** 申请人 */
    @Excel(name = "申请人")
    private String applyUser;

    /** 处理人 */
    @Excel(name = "处理人")
    private String handleUser;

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


    /** 申请描述 */
    @Excel(name = "申请描述")
    private String description;


}
