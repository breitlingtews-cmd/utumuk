package com.utum.borehole.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.borehole.domain.annotation.Uk2LiZhengColumn;
import com.utum.common.annotation.Excel;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/24
 */
@Data
public class ZkDesignImportDTO {
    /** 钻孔编号 */
    @NotNull(message = "钻孔编号不能为空")
    @Excel(name = "钻孔编号")
    private String boreholeCode;

    /** 钻孔类型 */
    @NotNull(message = "钻孔类型不能为空")
    @Excel(name = "钻孔类型")
    @Size(max = 60, message = "钻孔类型长度不能超过60字符")
    private String boreType;

    /**
     * 钻孔性质
     */
    @NotNull(message = "钻孔性质不能为空")
    @Excel(name = "钻孔性质")
    private String boreholeProperty;

    /** 设计深度 */
    @Excel(name = "钻孔深度")
    @Size(max = 60, message = "设计深度长度不能超过60字符")
    private String boreDepth;


    @Excel(name = "孔口直径")
    private Double holeDiameter;

    /**
     * 坐标北方向
     */
    @Excel(name = "投影坐标北/纬度")
    private Double coordinateN;

    /**
     * 坐标东方向
     */
    @Excel(name = "投影坐标东/经度")
    private Double coordinateE;

    /** 技术要求 */
    @Excel(name = "技术要求")
    @Size(max = 255, message = "技术要求长度不能超过255字符")
    private String boreRequireText;

//    @Excel(name = "工点名称")
    @Size(max = 30, message = "工点名称长度不能超过30字符")
    private String stationName;

//    @Excel(name = "结构物型式")
    @Size(max = 30, message = "结构物型式长度不能超过30字符")
    private String structureType;
}
