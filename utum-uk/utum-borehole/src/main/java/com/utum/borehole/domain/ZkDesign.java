package com.utum.borehole.domain;

import java.time.LocalDateTime;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.borehole.domain.annotation.Uk2LiZhengColumn;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 钻孔设计对象 zk_design
 *
 * @author gjh
 * @date 2024-04-23
 */
@Data
public class ZkDesign {
    /**
     * 主键id
     */
    private String id;

    /**
     * 钻孔编号
     */
    @NotNull(message = "钻孔编号不能为空")
    @Excel(name = "钻孔编号")
    @Uk2LiZhengColumn(index = 1, value = "钻孔编号")
    private String boreholeCode;

    /**
     * 钻孔类型
     */
    @NotNull(message = "钻孔类型不能为空")
    @Excel(name = "钻孔类型")
    @Size(max = 60, message = "钻孔类型长度不能超过60字符")
    @Uk2LiZhengColumn(index = 2, value = "勘探点类型")
    private String boreType;

    /**
     * 钻孔性质
     */
    @NotNull(message = "钻孔性质不能为空")
    @Excel(name = "钻孔性质")
    private String boreholeProperty;


    /**
     * 设计深度
     */
    @Excel(name = "钻孔深度")
    @Size(max = 60, message = "设计深度长度不能超过60字符")
    @Uk2LiZhengColumn(index = 7, value = "勘探深度")
    private String boreDepth;


    /**
     * 钻孔直径
     */
    @Excel(name = "孔口直径")
    @Uk2LiZhengColumn(index = 9, value = "钻孔直径")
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

    /**
     * 偏移量
     */
//    @Excel(name = "偏移量")
    private Double offsetValue;

    /**
     * 孔口标高
     */
//    @Excel(name = "孔口标高")
    private Double orificeElevation;

    /**
     * 水面标高
     */
//    @Excel(name = "水面标高")
    @Uk2LiZhengColumn(index = 6, value = "水面标高")
    private Double waterLevel;

    /**
     * 探井深度
     */
//    @Excel(name = "探井深度")
    @Uk2LiZhengColumn(index = 8, value = "探井深度")
    private Double wellDepth;


    /**
     * 技术要求
     */
    @Excel(name = "技术要求")
    @Size(max = 255, message = "技术要求长度不能超过255字符")
    private String boreRequireText;

    /**
     * 所属项目
     */
    @NotNull(message = "所属项目不能为空")
//    @Excel(name = "所属项目")
    private String belongProjectId;

    /**
     * 钻孔进度;0代表未开始，1代表进行中，2代表审核中，3代表完成，
     */
    @NotNull(message = "钻孔进度不能为空")
//    @Excel(name = "钻孔进度;0代表未开始，1代表进行中，2代表审核中，3代表完成，")
    private Integer boreStatus;

    /**
     * 是否冻结;0代表未冻结，1代表冻结
     */
    @NotNull(message = "冻结状态不能为空")
//    @Excel(name = "是否冻结;0代表未冻结，1代表冻结")
    private Integer isFrozen;

    /**
     * 钻孔创建人
     */
    @NotNull(message = "钻孔创建人不能为空")
//    @Excel(name = "钻孔创建人")
    @Size(max = 30, message = "创建人名称长度不能超过30字符")
    @Uk2LiZhengColumn(index = 13, value = "编录")
    private String boreCreator;

    @Excel(name = "里程")
    @Size(max = 30, message = "工点名称长度不能超过30字符")
    @Uk2LiZhengColumn(index = 13, value = "里程")
    private String stationName;

    //    @Excel(name = "结构物型式")
    @Size(max = 30, message = "结构物型式长度不能超过30字符")
    private String structureType;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
//    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
//    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 绘制类型
     */
//    @Excel(name = "绘制类型")
    private String geom;

    /**
     * epsg坐标值
     */
//    @Excel(name = "epsg坐标值")
    private Integer epsg;

    private Integer isPull;

    //地理信息WTK字符串(忽略数据库映射)
    @TableField(exist = false)
    private String geomWTK;  // 使其不参与数据库操作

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

    @TableField(exist = false)
    @Uk2LiZhengColumn(index = 12, value = "校对",needProgram = true)
    private String boreChecker;

    /**
     * 终孔时间 (忽略数据库映射，关联查询获取)
     */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime endingTime;


}
