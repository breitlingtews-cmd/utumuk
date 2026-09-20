package com.utum.soiltest.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 成果文件修订历史对象 geo_result_file_revision
 * 
 * @author utum
 * @date 2026-03-10
 */
public class GeoResultFileRevision {
    private static final long serialVersionUID = 1L;

    /** 主键ID(UUID) */
    private String id;

    /** 关联的审批记录ID */
    private String approvalId;

    /** 业务类型（1-7） */
    private String businessType;

    /** 钻孔编号（多文件类型时使用） */
    private String zkCode;

    /** 取样编号（多文件类型时使用） */
    private String sampCode;

    /** 版本号 */
    private Integer version;

    /** 修订文件路径 */
    private String filePath;

    /** 上传的文件原始名称 */
    private String fileName;

    /** 上传人ID */
    private Long uploaderId;

    /** 上传人名称 */
    private String uploaderName;

    /** 修订说明 */
    private String remark;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 删除标志 */
    private String delFlag;

    // ===== Getters and Setters =====
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getApprovalId() { return approvalId; }
    public void setApprovalId(String approvalId) { this.approvalId = approvalId; }

    public String getBusinessType() { return businessType; }
    public void setBusinessType(String businessType) { this.businessType = businessType; }

    public String getZkCode() { return zkCode; }
    public void setZkCode(String zkCode) { this.zkCode = zkCode; }

    public String getSampCode() { return sampCode; }
    public void setSampCode(String sampCode) { this.sampCode = sampCode; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public Long getUploaderId() { return uploaderId; }
    public void setUploaderId(Long uploaderId) { this.uploaderId = uploaderId; }

    public String getUploaderName() { return uploaderName; }
    public void setUploaderName(String uploaderName) { this.uploaderName = uploaderName; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public String getDelFlag() { return delFlag; }
    public void setDelFlag(String delFlag) { this.delFlag = delFlag; }
}
