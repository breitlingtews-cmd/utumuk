package com.utum.borehole.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.utum.borehole.domain.annotation.Uk2LiZhengColumn;
import com.utum.common.annotation.Excel;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 地层采取率信息 zk_stratum_description
 *
 * @author cq
 * @date 2024-04-22
 */
@Data
public class StrataRecoveryRateInfo {

    /**
     * 主键id
     */
    private String id;


    /**
     * 深度
     */
    @Uk2LiZhengColumn(index = 1, value = "深度")
    private Double stratumBottomDepth;
    /**
     * 岩心采取率
     */
    @Uk2LiZhengColumn(index = 2, value = "岩心采取率（%）")
    private String recoveryRatio;

    /**
     * RQD
     */

    @Uk2LiZhengColumn(index = 3, value = "RQD（%）")
    private String rockRqd;


    /**
     * 采取率参与否
     */
    @Uk2LiZhengColumn(index = 4, value = "采取率参与否")
    private String adoptionRateParticipation;

    /**
     * RQD参与否
     */
    @Uk2LiZhengColumn(index = 5, value = "RQD参与否")
    private String rqdParticipation;
    /**
     * 备注
     */
    @Uk2LiZhengColumn(index = 6, value = "备注")
    private String note;
}
