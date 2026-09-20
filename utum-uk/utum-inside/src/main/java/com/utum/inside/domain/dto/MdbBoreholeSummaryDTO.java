package com.utum.inside.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * MDB成果钻孔列表项
 */
@Data
public class MdbBoreholeSummaryDTO {

    private Integer zkid;

    private String boreholeCode;

    private String holeCode;

    private Double coordinateX;

    private Double coordinateY;

    private Object openingElevation;

    private Object holeElevation;

    private Double holeDepth;

    private Integer layerCount;

    private Integer strataCount;

    private Integer waterLevelCount;

    private Integer soilTestCount;

    private Integer standardPenetrationCount;

    private Integer dynamicPenetrationCount;

    private Integer rockTestCount;

    @JsonProperty("import_time")
    private String importTime;
}
