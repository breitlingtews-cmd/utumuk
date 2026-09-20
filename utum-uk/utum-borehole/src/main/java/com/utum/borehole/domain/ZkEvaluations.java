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
import javax.validation.constraints.Size;

/**
 * 钻孔评定对象 zk_evaluations
 * 
 * @author gjh
 * @date 2024-04-23
 */
@Data
public class ZkEvaluations
{
    /** 主键id */
    private String id;

    /** 钻孔id */
    @NotNull(message = "钻孔ID不能为空")
    @Excel(name = "钻孔id")
    private String boreholeId;

    /** 评价1 */
    @Size(max = 60, message = "评价1的长度不能超过60个字符")
    @Excel(name = "评价1")
    private String role1Results;

    /** 评价2 */
    @Size(max = 60, message = "评价2的长度不能超过60个字符")
    @Excel(name = "评价2")
    private String role2Results;

    /** 评价3 */
    @Size(max = 60, message = "评价3的长度不能超过60个字符")
    @Excel(name = "评价3")
    private String role3Results;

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
