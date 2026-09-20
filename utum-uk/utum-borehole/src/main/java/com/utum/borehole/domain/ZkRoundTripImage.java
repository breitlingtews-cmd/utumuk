package com.utum.borehole.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.common.annotation.Excel;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 回次记录对象 zk_round_trip
 *
 * @author cq
 * @date 2024-04-22
 */
@Data
public class ZkRoundTripImage {


    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 所属钻孔id
     */
    private String boreholeId;
    /**
     * 图片列表
     */
    private String imageUrl;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;







}
