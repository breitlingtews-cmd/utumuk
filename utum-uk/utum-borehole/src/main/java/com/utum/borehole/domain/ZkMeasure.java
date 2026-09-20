package com.utum.borehole.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.borehole.domain.annotation.Uk2LiZhengColumn;
import lombok.Data;
import com.utum.common.annotation.Excel;


import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 钻孔测量对象 zk_measure
 *
 * @author cq
 * @date 2024-04-22
 */
@Data
public class ZkMeasure {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 所属钻孔id
     */
//    @Excel(name = "所属钻孔id", type = Excel.Type.EXPORT)
    @NotNull(message = "所属钻孔id不能为空")
    private String boreholeId;

    /**
     * 测量钻孔编号
     */
    @Excel(name = "钻孔编号")
//    @NotNull
    private String boreholeCode;

    /**
     * 高程
     */
    @Excel(name = "钻孔高程(m)")
    @NotNull(message = "高程不能为空")
    @Uk2LiZhengColumn(index = 5, value = "孔口标高")
    private Double altitude;

    /**
     * 坐标东方向
     */
    @Excel(name = "投影坐标东/经度")
    @NotNull(message = "投影坐标东/经度不能为空")
    @Uk2LiZhengColumn(index = 3, value = "X坐标")
    private Double coordinateE;

    /**
     * 坐标北方向
     */
    @Excel(name = "投影坐标北/纬度")
    @NotNull(message = "投影坐标北/纬度")
    @Uk2LiZhengColumn(index = 4, value = "Y坐标")
    private Double coordinateN;

    /**
     * 地理
     */
//    @Excel(name = "地理")
    private String geom;

    /**
     * epsg编号
     */
//    @Excel(name = "epsg编号")
    @NotNull(message = "epsg编号不能为空")
    private Integer epsg;

    /**
     * 里程
     */
    @Excel(name = "里程")
    private String mileage;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    @Excel(name = "放点时间", type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 经度 (忽略数据库映射)
     */
    @TableField(exist = false)  // 使其不参与数据库操作
    private Double latitude;

    /**
     * 纬度 (忽略数据库映射)
     */
    @TableField(exist = false)  // 使其不参与数据库操作
    private Double longitude;


}
