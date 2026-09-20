package com.utum.soiltest.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import java.util.Date;
import java.util.List;

/** 原始记录独立校核，不使用成果审批的状态和签章。 */
@Data
public class OriginalRecordApproval {
    public static final String REVIEWER_ROLE_KEY = "verification";
    public static final String REVIEWER_ROLE_NAME = "校核人员";
    private String id;
    private String projectId;
    private String projectName;
    private String businessType;
    private String title;
    private String status;
    private String fileStatus;
    private String errorMessage;
    private String opinion;
    private Long submitterId;
    private String submitterName;
    private Long reviewerId;
    private String reviewerName;
    private String reviewerRoleKey = REVIEWER_ROLE_KEY;
    private String reviewerRoleName = REVIEWER_ROLE_NAME;
    private List<Reviewer> reviewerCandidates;
    private Integer sampleCount;
    private Integer version;
    private String previousId;
    @JsonIgnore private String requestKey;
    private String exportOptions;
    @JsonIgnore private String testerSignFile;
    @JsonIgnore private String reviewerSignFile;
    @JsonIgnore private String pendingFile;
    @JsonIgnore private String finalFile;
    @JsonIgnore private String jobToken;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") private Date updateTime;
    private boolean canReview;
    private boolean canWithdraw;
    private boolean canRetry;
    private boolean canResubmit;
    private boolean canNotify;
    private boolean canDelete;
    private boolean hasPendingFile;
    private boolean hasFinalFile;
    private boolean sourceChanged;
    private List<Item> items;
    private List<Action> actions;

    @Data
    public static class Reviewer {
        private Long userId;
        private String userName;
    }

    @Data
    public static class Item {
        private String id;
        private String approvalId;
        private String sampleKey;
        private String sampleNo;
        private String boreholeCode;
        private String sampleDepth;
        private Integer sortOrder;
        private String dataHash;
        private String sourceHash;
        @JsonIgnore private String snapshotJson;
        @JsonIgnore private String sourceFile;
        private boolean sourceChanged;
    }

    @Data
    public static class Action {
        private String id;
        private String approvalId;
        private String action;
        private Long userId;
        private String userName;
        private String opinion;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") private Date createTime;
    }

    @Data
    public static class Query {
        private String projectId;
        private String businessType;
        private String entrustId;
        private String keyword;
        private String status;
        private String scope;
        private String beginDate;
        private String endDate;
    }

    @Data
    public static class Submit {
        private String projectId;
        private String businessType;
        private String title;
        private List<String> sampleKeys;
        private List<String> dataHashes;
        private String requestKey;
        private String previousId;
        private Boolean includeWeatheringDegree;
        private String executionStandard;
        private Boolean instrumentChecked;
    }

    @Data
    public static class Candidate {
        private String sampleKey;
        private String sampleNo;
        private String boreholeCode;
        private String sampleDepth;
        private String fieldName;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") private Date updateTime;
        private String status;
        private String reason;
        private String dataHash;
        private boolean selectable;
    }
}
