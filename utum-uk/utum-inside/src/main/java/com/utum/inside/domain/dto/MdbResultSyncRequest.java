package com.utum.inside.domain.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 勘察报告辅助软件成果数据同步请求。
 */
@Data
public class MdbResultSyncRequest {

    private String id;

    private String projectId;

    private String sourceType;

    private String sourceProjectSerial;

    private String sourceDataPath;

    private String softwareVersion;

    private String remark;

    private List<MdbResultTablePayload> tables = new ArrayList<>();
}
