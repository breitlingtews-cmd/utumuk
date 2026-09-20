package com.utum.project.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

import javax.validation.constraints.NotNull;

/**
 * 项目对象 uk_project
 * 
 * @author huangboran
 * @date 2024-04-24
 */
public class UkProject extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 项目id */
    private String id;

    /** 项目名称 */
    @Excel(name = "项目名称")
    private String projectName;

    /** 工程编号 */
    @Excel(name = "工程编号")
    private String projectCode;

    /** 项目负责人 */
    @Excel(name = "项目负责人")
    private Long projectLeader;

    /** 项目所在地区 */
    @Excel(name = "项目所在地区")
    private String projectArea;

    /** 项目详细地址 */
    @Excel(name = "项目详细地址")
    private String projectLocation;

    /** 项目经纬度坐标 */
    @Excel(name = "项目经纬度坐标")
    private String projectCoordinates;

    /** 项目类型 */
    @Excel(name = "项目类型")
    private String projectType;

    /** 项目阶段 */
    @Excel(name = "项目阶段")
    private String projectStage;

    /** 计划开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "计划开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date projectPlanStartTime;

    /** 计划结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "计划结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date projectPlanEndTime;

    /** 勘察单位 */
    @Excel(name = "勘察单位")
    private String surveyCompany;

    /** 土工试验单位 */
    @Excel(name = "土工试验单位")
    private String soilTestCompany;

    /** 业主单位 */
    @Excel(name = "业主单位")
    private String ownerCompany;

    /** 分包单位 */
    @Excel(name = "分包单位")
    private String subpackageCompany;

    /** 项目简介 */
    @Excel(name = "项目简介")
    private String projectDescription;

    /** 项目图片地址 */
    @Excel(name = "项目图片地址")
    private String projectImageUrl;

    /** 是否企业项目 */
    @Excel(name = "项目部门ID")
    private Long belongDeptId;

    /** 项目简写 */
    @Excel(name = "项目简写")
    private String projectAbbreviation;


    /** 专业负责人 */
    @Excel(name = "专业负责人ID")
    private Long professionalLeader;

    /** 检查人 */
    @Excel(name = "检查人ID")
    private Long checker;

    /** 第一负责人 */
    @Excel(name = "第一负责人ID")
    private Long firstLeader;

    /** 第二负责人 */
    @Excel(name = "第二负责人ID")
    private Long secondLeader;

    /** 专业负责人 */
    @Excel(name = "专业负责人ID")
    private Long specialtyLeader;

    /** 现场负责人 */
    @Excel(name = "现场负责人ID")
    private Long siteLeader;

    /**
     * 项目配置
     */
    private String projectConfig;


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setProjectName(String projectName)
    {
        this.projectName = projectName;
    }

    public String getProjectName() 
    {
        return projectName;
    }
    public void setProjectCode(String projectCode) 
    {
        this.projectCode = projectCode;
    }

    public String getProjectCode() 
    {
        return projectCode;
    }
    public void setProjectLeader(Long projectLeader) 
    {
        this.projectLeader = projectLeader;
    }

    public Long getProjectLeader() 
    {
        return projectLeader;
    }
    public void setProjectArea(String projectArea) 
    {
        this.projectArea = projectArea;
    }

    public String getProjectArea() 
    {
        return projectArea;
    }
    public void setProjectLocation(String projectLocation) 
    {
        this.projectLocation = projectLocation;
    }

    public String getProjectLocation() 
    {
        return projectLocation;
    }
    public void setProjectCoordinates(String projectCoordinates) 
    {
        this.projectCoordinates = projectCoordinates;
    }

    public String getProjectCoordinates() 
    {
        return projectCoordinates;
    }
    public void setProjectType(String projectType) 
    {
        this.projectType = projectType;
    }

    public String getProjectType() 
    {
        return projectType;
    }
    public void setProjectStage(String projectStage) 
    {
        this.projectStage = projectStage;
    }

    public String getProjectStage() 
    {
        return projectStage;
    }
    public void setProjectPlanStartTime(Date projectPlanStartTime) 
    {
        this.projectPlanStartTime = projectPlanStartTime;
    }

    public Date getProjectPlanStartTime() 
    {
        return projectPlanStartTime;
    }
    public void setProjectPlanEndTime(Date projectPlanEndTime) 
    {
        this.projectPlanEndTime = projectPlanEndTime;
    }

    public Date getProjectPlanEndTime() 
    {
        return projectPlanEndTime;
    }
    public void setSurveyCompany(String surveyCompany) 
    {
        this.surveyCompany = surveyCompany;
    }

    public String getSurveyCompany() 
    {
        return surveyCompany;
    }
    public void setSoilTestCompany(String soilTestCompany) 
    {
        this.soilTestCompany = soilTestCompany;
    }

    public String getSoilTestCompany() 
    {
        return soilTestCompany;
    }
    public void setOwnerCompany(String ownerCompany) 
    {
        this.ownerCompany = ownerCompany;
    }

    public String getOwnerCompany() 
    {
        return ownerCompany;
    }
    public void setSubpackageCompany(String subpackageCompany) 
    {
        this.subpackageCompany = subpackageCompany;
    }

    public String getSubpackageCompany() 
    {
        return subpackageCompany;
    }
    public void setProjectDescription(String projectDescription) 
    {
        this.projectDescription = projectDescription;
    }

    public String getProjectDescription() 
    {
        return projectDescription;
    }
    public void setProjectImageUrl(String projectImageUrl) 
    {
        this.projectImageUrl = projectImageUrl;
    }

    public String getProjectImageUrl() 
    {
        return projectImageUrl;
    }
    public void setbelongDeptId(Long belongDeptId)
    {
        this.belongDeptId = belongDeptId;
    }

    public Long getbelongDeptId()
    {
        return belongDeptId;
    }

    public String getProjectConfig() {
        return projectConfig;
    }

    public void setProjectConfig(String projectConfig) {
        this.projectConfig = projectConfig;
    }

    public String getProjectAbbreviation() {
        return projectAbbreviation;
    }

    public void setProjectAbbreviation(String projectAbbreviation) {
        this.projectAbbreviation = projectAbbreviation;
    }

    public Long getProfessionalLeader() {
        return professionalLeader;
    }

    public void setProfessionalLeader(Long professionalLeader) {
        this.professionalLeader = professionalLeader;
    }

    public Long getChecker() {
        return checker;
    }

    public void setChecker(Long checker) {
        this.checker = checker;
    }

    public Long getFirstLeader() {
        return firstLeader;
    }

    public void setFirstLeader(Long firstLeader) {
        this.firstLeader = firstLeader;
    }

    public Long getSecondLeader() {
        return secondLeader;
    }

    public void setSecondLeader(Long secondLeader) {
        this.secondLeader = secondLeader;
    }

    public Long getSpecialtyLeader() {
        return specialtyLeader;
    }

    public void setSpecialtyLeader(Long specialtyLeader) {
        this.specialtyLeader = specialtyLeader;
    }

    public Long getSiteLeader() {
        return siteLeader;
    }

    public void setSiteLeader(Long siteLeader) {
        this.siteLeader = siteLeader;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("projectName", getProjectName())
            .append("projectCode", getProjectCode())
            .append("projectLeader", getProjectLeader())
            .append("projectArea", getProjectArea())
            .append("projectLocation", getProjectLocation())
            .append("projectCoordinates", getProjectCoordinates())
            .append("projectType", getProjectType())
            .append("projectStage", getProjectStage())
            .append("projectPlanStartTime", getProjectPlanStartTime())
            .append("projectPlanEndTime", getProjectPlanEndTime())
            .append("surveyCompany", getSurveyCompany())
            .append("soilTestCompany", getSoilTestCompany())
            .append("ownerCompany", getOwnerCompany())
            .append("subpackageCompany", getSubpackageCompany())
            .append("projectDescription", getProjectDescription())
            .append("projectImageUrl", getProjectImageUrl())
            .append("belongDeptId", getbelongDeptId())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .append("professionalLeader", getProfessionalLeader())
            .append("checker", getChecker())
            .append("firstLeader", getFirstLeader())
            .append("secondLeader", getSecondLeader())
            .append("specialtyLeader", getSpecialtyLeader())
            .append("siteLeader", getSiteLeader())
            .append("projectAbbreviation", getProjectAbbreviation())
            .toString();
    }
}
