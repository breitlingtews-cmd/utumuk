package com.utum.borehole.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.common.annotation.Excel;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/29
 */
@Data
public class ZkWaterLevelV85 {
    /** 主键id */
    private Long id;

    /** 所属开孔钻孔id */
    @NotNull(message = "钻孔编号不能为空")
    @Excel(name = "钻孔编号")
    private Long boreholeId;

    /** 地下水类型 */
    @Excel(name = "地下水类型")
    private String groundwaterType;

    /** 地下水温 */
    @Excel(name = "地下水温")
    private Double groundwaterTemperature;

    /** 水位 */
    @Excel(name = "水位")
    private Double waterLevel;

    /** 水位记录时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "水位记录时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime waterTime;



}
