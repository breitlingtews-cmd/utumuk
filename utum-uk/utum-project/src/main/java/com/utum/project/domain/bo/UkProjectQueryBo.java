package com.utum.project.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.common.annotation.Excel;
import com.utum.common.core.domain.BaseEntity;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 项目对象 uk_project
 * 
 * @author huangboran
 * @date 2024-04-24
 */
@Data
public class UkProjectQueryBo
{
    // 用户ID
    private Long userId;

    private String id;

    /** 项目名称 */
    private String projectName;

    /** 项目名称宽松匹配模式，仅用于需要逐字符模糊查询的场景 */
    private String projectNameFuzzy;

    /** 工程编号 */
    private String projectCode;

    /** 项目负责人 */
    private Long projectLeader;

    /** 项目所在地区 */
    private String projectArea;

    /** 项目详细地址 */
    private String projectLocation;

    /** 项目经纬度坐标 */
    private String projectCoordinates;

    /** 项目类型 */
    private String projectType;

    /** 项目阶段 */
    private String projectStage;

    /** 计划开始时间 */
    private Date projectPlanStartTime;

    /** 计划结束时间 */
    private Date projectPlanEndTime;

    /** 勘察单位 */
    private String surveyCompany;

    /** 土工试验单位 */
    private String soilTestCompany;

    /** 业主单位 */
    private String ownerCompany;

    /** 分包单位 */
    private String subpackageCompany;

    /** 项目简介 */
    private String projectDescription;

    /** 项目图片地址 */
    private String projectImageUrl;

    /** 项目部门ID */
    private Long belongDeptId;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    private Boolean coProjectQuery;

    private  String subDeptIds;





}
