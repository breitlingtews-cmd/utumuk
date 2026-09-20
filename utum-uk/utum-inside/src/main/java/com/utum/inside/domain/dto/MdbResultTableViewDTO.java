package com.utum.inside.domain.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * 成果数据表格视图。
 */
@Data
public class MdbResultTableViewDTO {

    private Boolean success = true;

    private List<LinkedHashMap<String, Object>> columns = new ArrayList<>();

    private List<LinkedHashMap<String, Object>> data = new ArrayList<>();

    private Integer total = 0;

    private Integer pageNum = 1;

    private Integer pageSize = 100;
}
