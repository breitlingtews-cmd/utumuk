package com.utum.inside.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * 单个钻孔的MDB成果数据
 */
@Data
public class MdbBoreholeContent {

    private Integer zkid;

    private String boreholeCode;

    private String holeCode;

    private Double coordinateX;

    private Double coordinateY;

    private Object openingElevation;

    private Object holeElevation;

    private Double holeDepth;

    private Integer layerCount;

    @JsonProperty("import_time")
    private String importTime;

    private String itemGuid;

    private LinkedHashMap<String, Object> info = new LinkedHashMap<>();

    private List<LinkedHashMap<String, Object>> strata = new ArrayList<>();

    private List<LinkedHashMap<String, Object>> waterLevels = new ArrayList<>();

    private List<LinkedHashMap<String, Object>> soilTests = new ArrayList<>();

    private List<LinkedHashMap<String, Object>> standardPenetrationTests = new ArrayList<>();

    private List<LinkedHashMap<String, Object>> dynamicPenetrationTests = new ArrayList<>();

    private List<LinkedHashMap<String, Object>> rockTests = new ArrayList<>();
}
