package com.utum.soiltest.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.common.core.domain.BaseEntity;

/**
 * 成果审批流程对象 geo_result_approval
 * 
 * @author utum
 * @date 2026-01-13
 */
public class GeoResultApproval extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 主键ID(UUID) */
    private String id;

    /** 项目ID */
    private String projectId;

    /** 业务类型（逗号分隔，如1,2,3,4,5,6,7；6:抗剪曲线，7:e-P/e-logP曲线） */
    private String businessType;

    /** 业务ID */
    private String businessId;

    /** 生成类型JSON（如{"1":"auto","2":"manual"}，auto=自动生成，manual=手动上传） */
    private String generateType;

    /** 审核状态（0:待提交人确认, 1:同级审批中, 2:负责人/审定中, 3:系统自动批准中, 4:已通过, 5:驳回） */
    private Integer auditStatus;

    /** 提交人ID */
    private Long submitterId;

    /** 审定人ID */
    private Long reviewerId;

    /** 批准人ID */
    private Long approverId;

    /** 审核人ID */
    private Long auditorId;

    /** 试验确认人ID（旧字段，保留用于历史记录展示，新流程不再写入） */
    private Long testerId;

    /** 土工试验确认人ID（业务类型1、6、7） */
    private Long soilTesterId;

    /** 岩石试验确认人ID（业务类型2:岩石单轴, 3:岩石点荷载） */
    private Long rockTesterId;

    /** 水工试验确认人ID（业务类型4:水腐蚀性, 5:土可溶盐） */
    private Long waterTesterId;

    /** 校对确认人ID */
    private Long checkerId;

    /** 审定角色确认人ID */
    private Long authorizeId;

    /** 现场/专业负责人审批人ID */
    private Long responsibleLeaderId;

    /** 负责人审批类型：site=现场负责人，specialty=专业负责人 */
    private String responsibleLeaderType;

    /** 提交时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date submitTime;

    /** 审核时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditTime;

    /** 试验确认时间（旧字段，保留用于历史记录展示，新流程不再写入） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date testerTime;

    /** 土工试验确认时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date soilTesterTime;

    /** 岩石试验确认时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date rockTesterTime;

    /** 水工试验确认时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date waterTesterTime;

    /** 校对确认时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date checkerTime;

    /** 审核确认时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditorTime;

    /** 审定时间（第一负责人） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reviewerTime;

    /** 批准时间（第二负责人） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approverTime;

    /** 审定角色确认时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date authorizeTime;

    /** 现场/专业负责人审批时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date responsibleLeaderTime;

    /** 成果文件地址 */
    private String resultFilePath;

    /** 删除标志 */
    private String delFlag;

    /** 提交人名称（非数据库字段） */
    private String submitterName;

    /** 审定人名称（非数据库字段） */
    private String reviewerName;

    /** 批准人名称（非数据库字段） */
    private String approverName;

    /** 审核人名称（非数据库字段） */
    private String auditorName;

    /** 试验确认人名称（非数据库字段） */
    private String testerName;

    /** 土工试验确认人名称（非数据库字段） */
    private String soilTesterName;

    /** 岩石试验确认人名称（非数据库字段） */
    private String rockTesterName;

    /** 水工试验确认人名称（非数据库字段） */
    private String waterTesterName;

    /** 校对确认人名称（非数据库字段） */
    private String checkerName;

    /** 审定角色确认人名称（非数据库字段） */
    private String authorizeName;

    /** 现场/专业负责人审批人名称（非数据库字段） */
    private String responsibleLeaderName;

    /** 退回来源状态（记录从哪个节点退回，用于跳转逻辑） */
    private Integer returnFromStatus;

    /** 取样编号（非数据库字段） */
    private String sampingCode;

    /** 项目名称（非数据库字段，JOIN查询） */
    private String projectName;

    // ===== Getters and Setters =====
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProjectId() { return projectId; }
    public void setProjectId(String projectId) { this.projectId = projectId; }

    public String getBusinessType() { return businessType; }
    public void setBusinessType(String businessType) { this.businessType = businessType; }

    public String getBusinessId() { return businessId; }
    public void setBusinessId(String businessId) { this.businessId = businessId; }

    public String getGenerateType() { return generateType; }
    public void setGenerateType(String generateType) { this.generateType = generateType; }

    public Integer getAuditStatus() { return auditStatus; }
    public void setAuditStatus(Integer auditStatus) { this.auditStatus = auditStatus; }

    public Long getSubmitterId() { return submitterId; }
    public void setSubmitterId(Long submitterId) { this.submitterId = submitterId; }

    public Long getReviewerId() { return reviewerId; }
    public void setReviewerId(Long reviewerId) { this.reviewerId = reviewerId; }

    public Long getApproverId() { return approverId; }
    public void setApproverId(Long approverId) { this.approverId = approverId; }

    public Long getAuditorId() { return auditorId; }
    public void setAuditorId(Long auditorId) { this.auditorId = auditorId; }

    public Date getSubmitTime() { return submitTime; }
    public void setSubmitTime(Date submitTime) { this.submitTime = submitTime; }

    public Date getAuditTime() { return auditTime; }
    public void setAuditTime(Date auditTime) { this.auditTime = auditTime; }

    public String getResultFilePath() { return resultFilePath; }
    public void setResultFilePath(String resultFilePath) { this.resultFilePath = resultFilePath; }

    public String getDelFlag() { return delFlag; }
    public void setDelFlag(String delFlag) { this.delFlag = delFlag; }

    public String getSubmitterName() { return submitterName; }
    public void setSubmitterName(String submitterName) { this.submitterName = submitterName; }

    public String getReviewerName() { return reviewerName; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }

    public String getApproverName() { return approverName; }
    public void setApproverName(String approverName) { this.approverName = approverName; }

    public String getAuditorName() { return auditorName; }
    public void setAuditorName(String auditorName) { this.auditorName = auditorName; }

    public Long getTesterId() { return testerId; }
    public void setTesterId(Long testerId) { this.testerId = testerId; }

    public Long getSoilTesterId() { return soilTesterId; }
    public void setSoilTesterId(Long soilTesterId) { this.soilTesterId = soilTesterId; }

    public Long getRockTesterId() { return rockTesterId; }
    public void setRockTesterId(Long rockTesterId) { this.rockTesterId = rockTesterId; }

    public Long getWaterTesterId() { return waterTesterId; }
    public void setWaterTesterId(Long waterTesterId) { this.waterTesterId = waterTesterId; }

    public Long getCheckerId() { return checkerId; }
    public void setCheckerId(Long checkerId) { this.checkerId = checkerId; }

    public Date getTesterTime() { return testerTime; }
    public void setTesterTime(Date testerTime) { this.testerTime = testerTime; }

    public Date getSoilTesterTime() { return soilTesterTime; }
    public void setSoilTesterTime(Date soilTesterTime) { this.soilTesterTime = soilTesterTime; }

    public Date getRockTesterTime() { return rockTesterTime; }
    public void setRockTesterTime(Date rockTesterTime) { this.rockTesterTime = rockTesterTime; }

    public Date getWaterTesterTime() { return waterTesterTime; }
    public void setWaterTesterTime(Date waterTesterTime) { this.waterTesterTime = waterTesterTime; }

    public Date getCheckerTime() { return checkerTime; }
    public void setCheckerTime(Date checkerTime) { this.checkerTime = checkerTime; }

    public Date getAuditorTime() { return auditorTime; }
    public void setAuditorTime(Date auditorTime) { this.auditorTime = auditorTime; }

    public Date getReviewerTime() { return reviewerTime; }
    public void setReviewerTime(Date reviewerTime) { this.reviewerTime = reviewerTime; }

    public Date getApproverTime() { return approverTime; }
    public void setApproverTime(Date approverTime) { this.approverTime = approverTime; }

    public String getTesterName() { return testerName; }
    public void setTesterName(String testerName) { this.testerName = testerName; }

    public String getSoilTesterName() { return soilTesterName; }
    public void setSoilTesterName(String soilTesterName) { this.soilTesterName = soilTesterName; }

    public String getRockTesterName() { return rockTesterName; }
    public void setRockTesterName(String rockTesterName) { this.rockTesterName = rockTesterName; }

    public String getWaterTesterName() { return waterTesterName; }
    public void setWaterTesterName(String waterTesterName) { this.waterTesterName = waterTesterName; }

    public String getCheckerName() { return checkerName; }
    public void setCheckerName(String checkerName) { this.checkerName = checkerName; }

    public Long getAuthorizeId() { return authorizeId; }
    public void setAuthorizeId(Long authorizeId) { this.authorizeId = authorizeId; }

    public Long getResponsibleLeaderId() { return responsibleLeaderId; }
    public void setResponsibleLeaderId(Long responsibleLeaderId) { this.responsibleLeaderId = responsibleLeaderId; }

    public String getResponsibleLeaderType() { return responsibleLeaderType; }
    public void setResponsibleLeaderType(String responsibleLeaderType) { this.responsibleLeaderType = responsibleLeaderType; }

    public Date getAuthorizeTime() { return authorizeTime; }
    public void setAuthorizeTime(Date authorizeTime) { this.authorizeTime = authorizeTime; }

    public Date getResponsibleLeaderTime() { return responsibleLeaderTime; }
    public void setResponsibleLeaderTime(Date responsibleLeaderTime) { this.responsibleLeaderTime = responsibleLeaderTime; }

    public String getAuthorizeName() { return authorizeName; }
    public void setAuthorizeName(String authorizeName) { this.authorizeName = authorizeName; }

    public String getResponsibleLeaderName() { return responsibleLeaderName; }
    public void setResponsibleLeaderName(String responsibleLeaderName) { this.responsibleLeaderName = responsibleLeaderName; }

    public String getSampingCode() { return sampingCode; }
    public void setSampingCode(String sampingCode) { this.sampingCode = sampingCode; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public Integer getReturnFromStatus() { return returnFromStatus; }
    public void setReturnFromStatus(Integer returnFromStatus) { this.returnFromStatus = returnFromStatus; }

    public String getBusinessTypeName() {
        if (businessType == null || businessType.isEmpty()) {
            return "";
        }
        java.util.Map<String, String> nameMap = new java.util.HashMap<>();
        nameMap.put("1", "岩土试验");
        nameMap.put("2", "岩石单轴");
        nameMap.put("3", "岩石点荷载");
        nameMap.put("4", "水腐蚀性");
        nameMap.put("5", "土可溶盐");
        nameMap.put("6", "抗剪曲线");
        nameMap.put("7", "e-P/e-logP曲线");
        StringBuilder sb = new StringBuilder();
        for (String type : businessType.split(",")) {
            String name = nameMap.getOrDefault(type.trim(), "未知");
            if (sb.length() > 0) sb.append(",");
            sb.append(name);
        }
        return sb.toString();
    }
}
