package com.utum.soiltest.domain.vo;

/**
 * 报告人员信息VO
 * 包含生成成果报告所需的所有人员信息
 * 
 * @author gemini
 * @date 2026-02-07
 */
public class ReportPersonnelInfo {
    /** 第一负责人名称 */
    private String firstLeaderName;
    
    /** 第二负责人名称 */
    private String secondLeaderName;
    
    /** 试验人名称 */
    private String testerName;
    
    /** 校对人名称 */
    private String checkerName;
    
    /** 审核人名称 */
    private String auditorName;
    
    /** 审定人名称 */
    private String authorizeName;
    
    /** 批准人名称（reviewer） */
    private String reviewerName;
    
    /** 批准人名称（approver） */
    private String approverName;
    
    // ========== 电子签名路径 ==========
    
    /** 第一负责人签名路径 */
    private String firstLeaderSign;
    
    /** 第二负责人签名路径 */
    private String secondLeaderSign;
    
    /** 试验人签名路径 */
    private String testerSign;
    
    /** 校对人签名路径 */
    private String checkerSign;
    
    /** 审核人签名路径 */
    private String auditorSign;
    
    /** 审定人签名路径 */
    private String authorizeSign;
    
    /** 批准人签名路径（reviewer） */
    private String reviewerSign;
    
    /** 批准人签名路径（approver） */
    private String approverSign;

    public String getFirstLeaderName() {
        return firstLeaderName;
    }

    public void setFirstLeaderName(String firstLeaderName) {
        this.firstLeaderName = firstLeaderName;
    }

    public String getSecondLeaderName() {
        return secondLeaderName;
    }

    public void setSecondLeaderName(String secondLeaderName) {
        this.secondLeaderName = secondLeaderName;
    }

    public String getTesterName() {
        return testerName;
    }

    public void setTesterName(String testerName) {
        this.testerName = testerName;
    }

    public String getCheckerName() {
        return checkerName;
    }

    public void setCheckerName(String checkerName) {
        this.checkerName = checkerName;
    }

    public String getAuditorName() {
        return auditorName;
    }

    public void setAuditorName(String auditorName) {
        this.auditorName = auditorName;
    }

    public String getAuthorizeName() {
        return authorizeName;
    }

    public void setAuthorizeName(String authorizeName) {
        this.authorizeName = authorizeName;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public String getApproverName() {
        return approverName;
    }

    public void setApproverName(String approverName) {
        this.approverName = approverName;
    }
    
    // ========== 签名路径 Getter/Setter ==========
    
    public String getFirstLeaderSign() {
        return firstLeaderSign;
    }

    public void setFirstLeaderSign(String firstLeaderSign) {
        this.firstLeaderSign = firstLeaderSign;
    }

    public String getSecondLeaderSign() {
        return secondLeaderSign;
    }

    public void setSecondLeaderSign(String secondLeaderSign) {
        this.secondLeaderSign = secondLeaderSign;
    }

    public String getTesterSign() {
        return testerSign;
    }

    public void setTesterSign(String testerSign) {
        this.testerSign = testerSign;
    }

    public String getCheckerSign() {
        return checkerSign;
    }

    public void setCheckerSign(String checkerSign) {
        this.checkerSign = checkerSign;
    }

    public String getAuditorSign() {
        return auditorSign;
    }

    public void setAuditorSign(String auditorSign) {
        this.auditorSign = auditorSign;
    }

    public String getAuthorizeSign() {
        return authorizeSign;
    }

    public void setAuthorizeSign(String authorizeSign) {
        this.authorizeSign = authorizeSign;
    }

    public String getReviewerSign() {
        return reviewerSign;
    }

    public void setReviewerSign(String reviewerSign) {
        this.reviewerSign = reviewerSign;
    }

    public String getApproverSign() {
        return approverSign;
    }

    public void setApproverSign(String approverSign) {
        this.approverSign = approverSign;
    }
}
