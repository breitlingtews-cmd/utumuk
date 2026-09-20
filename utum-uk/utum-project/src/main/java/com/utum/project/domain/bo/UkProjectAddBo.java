package com.utum.project.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.common.annotation.Excel;
import com.utum.common.core.domain.BaseEntity;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.Map;

/**
 * 项目对象 uk_project
 * 
 * @author huangboran
 * @date 2024-04-24
 */
@Data
public class UkProjectAddBo
{
    private static final long serialVersionUID = 1L;

    /** 项目id */
    private String id;

    /** 项目名称 */
    @NotNull(message = "项目名称不能为空")
    @Size(min = 3, max = 150, message = "项目名称长度不能超过150个字符")
    private String projectName;

    /** 工程编号,合同编号 */
//    @NotNull(message = "工程编号不能为空")
//    @Size(min = 3, max = 60, message = "工程编号长度不能超过60个字符")
    private String projectCode;

    /** 项目负责人 */
    @NotNull(message = "项目负责人不能为空")
    private Long projectLeader;

    /** 项目所在地区 */
    @NotNull(message = "项目所在地区不能为空")
    @Size(min = 0, max = 60, message = "项目所在地区长度不能超过60个字符")
    private String projectArea;

    /** 项目详细地址 */
    @NotNull(message = "项目详细地址不能为空")
    @Size(min = 0, max = 60, message = "项目详细地址长度不能超过60个字符")
    private String projectLocation;


    /** 项目简写 */
    private String projectAbbreviation;


    /** 专业负责人 */
    @NotNull(message = "专业负责人不能为空")
    private Long professionalLeader;

    /** 检查人 */
    @NotNull(message = "检查人不能为空")
    private Long checker;

    /** 第一负责人 */
    private Long firstLeader;

    /** 第二负责人 */
    private Long secondLeader;

    /** 专业负责人 */
    private Long specialtyLeader;

    /** 现场负责人 */
    private Long siteLeader;

    /** 第一负责人是否在请求中显式传入 */
    @Setter(AccessLevel.NONE)
    private boolean firstLeaderPresent;

    /** 第二负责人是否在请求中显式传入 */
    @Setter(AccessLevel.NONE)
    private boolean secondLeaderPresent;

    /** 专业负责人是否在请求中显式传入 */
    @Setter(AccessLevel.NONE)
    private boolean specialtyLeaderPresent;

    /** 现场负责人是否在请求中显式传入 */
    @Setter(AccessLevel.NONE)
    private boolean siteLeaderPresent;

    /** 项目经纬度坐标 */
    @NotNull
    private String projectCoordinates;

    /** 项目类型 */
    @NotNull
    private String projectType;

    /** 项目阶段 */
    private String projectStage;

    /** 计划开始时间 */
    @NotNull
    private Date projectPlanStartTime;

    /** 计划结束时间 */
    @NotNull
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

    /** 创建时间 */
    private Date updateTime;

    /**
     * 项目配置
     */
    private String projectConfig;



    /**
     * 扩展字段
     */
    private Map<String, Object> extraParams;

//    /**
//     * 合同名称
//     */
//    private String contractName;
//
//    /**
//     * 分项名称
//     */
//    private String contractItem;

    public void setFirstLeader(Long firstLeader) {
        this.firstLeader = firstLeader;
        this.firstLeaderPresent = true;
    }

    public void setSecondLeader(Long secondLeader) {
        this.secondLeader = secondLeader;
        this.secondLeaderPresent = true;
    }

    public void setSpecialtyLeader(Long specialtyLeader) {
        this.specialtyLeader = specialtyLeader;
        this.specialtyLeaderPresent = true;
    }

    public void setSiteLeader(Long siteLeader) {
        this.siteLeader = siteLeader;
        this.siteLeaderPresent = true;
    }

}
