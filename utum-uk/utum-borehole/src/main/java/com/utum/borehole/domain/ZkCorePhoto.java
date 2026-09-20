package com.utum.borehole.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 岩芯照片对象 zk_core_photo
 * 
 * @author huangboran
 * @date 2024-06-11
 */
@Data
public class ZkCorePhoto extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 拍照图片地址 */
    @Excel(name = "拍照图片地址")
    private String images;

    /** 图片类型 */
    @Excel(name = "图片类型" )
    private String imageType;

    /** 目标生成的图片地址 */
    @Excel(name = "目标生成的图片地址")
    private String targetUrl;

    /** 关联id */
    @Excel(name = "关联id")
    private String boreholeId;

    /** 序号 */
    @Excel(name = "序号")
    private Integer sort;

    /** 开始深度 */
    @Excel(name = "开始深度")
    private String startDepth;

    /** 结束深度 */
    @Excel(name = "结束深度")
    private String endDepth;

    /** 岩芯箱数 */
    @Excel(name = "岩芯箱数")
    private Integer count;

    /** 描述 */
    @Excel(name = "描述")
    private String description;


}
