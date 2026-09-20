package com.utum.borehole.domain;

import com.utum.common.annotation.Excel;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author : huangboran
 * @date : 2024-12-17-14:57
 * @description : 同步委托样品更新
 **/
@Data
public class EntrustSampingUpdate {

    private String id;

    /** 钻孔编号 */
    private String zkCode;

    /** 样品编号 */

    private String sampingCode;

    /** 样品深度 */

    private String sampingDepth;

    /** 野外定名 */

    private String sampingName;

    /** 地层编号 */

    private String stratumCode;

    /** 取样类型 */

    private String smapingType;

    /** 颜色 */

    private String color;

    /** 状态 */

    private String status;

    /** 收样人 */

    private String receivingUser;

    /** 收样时间 */

    private String receivingTime;

    /** 试验状态 0 已委托  1 已收样  2已分样 */

    private Integer smapingStatus;

    /** 样品定名 */

    private String fieldName;

    /** 包含物 */

    private String inclusion;

    /** 是否开土 */

    private String isExcavation;

    /** 试验数据 */

    private String data;

    /** 所属委托 */

    private String entrustId;

    /** 所属样品Id */

    private String sampingId;

    /** 委托序号 */

    private Integer entrustOrder;

    /** 包装是否完整 */

    private Integer isPackagingIntact;

    /** 样签是否完整 */

    private Integer areLabelsComplete;

    /** 样品数量 */

    private Integer sampleQuantity;

    /** 样品包装 */

    private String samplePackaging;

    /** 取样类型 */

    private String type;

    /** 批次顺序号 */

    private String batchId;

    /** 批次试样编号 */

    private String batchSampleNumber;

    private LocalDateTime samplingTime;

}
