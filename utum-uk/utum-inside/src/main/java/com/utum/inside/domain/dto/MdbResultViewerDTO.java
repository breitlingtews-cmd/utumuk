package com.utum.inside.domain.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * MDB成果页面总览数据
 */
@Data
public class MdbResultViewerDTO {

    private LinkedHashMap<String, Object> record = new LinkedHashMap<>();

    private LinkedHashMap<String, Object> baseInfo = new LinkedHashMap<>();

    private LinkedHashMap<String, Object> siteCondition = new LinkedHashMap<>();

    private LinkedHashMap<String, Object> structureCondition = new LinkedHashMap<>();

    private LinkedHashMap<String, Object> foundationPlan = new LinkedHashMap<>();

    private LinkedHashMap<String, Object> technicalAdvice = new LinkedHashMap<>();

    private LinkedHashMap<String, Object> siteGroundWater = new LinkedHashMap<>();

    private List<LinkedHashMap<String, Object>> siteStrata = new ArrayList<>();

    private LinkedHashMap<String, Integer> tableSummary = new LinkedHashMap<>();

    private Integer boreholeCount;
}
