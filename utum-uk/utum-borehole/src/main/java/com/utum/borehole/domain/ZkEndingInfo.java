package com.utum.borehole.domain;

import java.time.LocalDateTime;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.borehole.domain.annotation.Uk2LiZhengColumn;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 终孔记录对象 zk_ending_info
 *
 * @author gjh
 * @date 2024-04-23
 */
@Data
public class ZkEndingInfo {
    /**
     * 主键id
     */
    private String id;

    /**
     * 所属开孔钻孔id
     */
    @NotNull(message = "所属开孔钻孔ID不能为空")
//    @Excel(name = "所属开孔钻孔id")
    private String boreholeId;

    /**
     * 过程记录
     */
    @Size(max = 60, message = "过程记录最多60个字符")
    @Excel(name = "过程记录")
    private String processDescription;

    /**
     * 图片
     */
//    @Excel(name = "图片")
    private String imagesUrls;

    /**
     * 结束时间
     */
    @NotNull(message = "结束时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Uk2LiZhengColumn(index = 11, value = "勘探结束日期", needProgram = true, needHandleDate = true)
    @Excel(name = "终孔时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endingTime;

    /**
     * 封孔材料
     */
    @Size(max = 60, message = "封孔材料最多60个字符")
    @Excel(name = "封孔材料")
    private String holeSealingMaterial;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
//    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
