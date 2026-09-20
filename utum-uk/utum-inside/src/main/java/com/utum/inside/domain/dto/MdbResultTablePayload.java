package com.utum.inside.domain.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * 勘察报告辅助软件上传的单张成果表数据。
 */
@Data
public class MdbResultTablePayload {

    private String tableName;

    private String sourceTableName;

    private List<LinkedHashMap<String, Object>> columns = new ArrayList<>();

    private List<LinkedHashMap<String, Object>> records = new ArrayList<>();
}
