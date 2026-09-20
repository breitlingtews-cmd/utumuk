package com.utum.stratum.domain.bo;

import com.utum.stratum.domain.UkStandardStratum;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author cq
 * @description 插入标准层的参数
 * @date 2024/6/4
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class InsertUkStandardStratumBo extends UkStandardStratum {
    /**
     * 主层编号
     */
    private String mainLayerCode;
    /**
     * 次层编号
     */
    private String subLayerCode;
    /**
     * 亚层编号
     */
    private String tertiaryLayerCode;
    private Integer level; //插入的层级
}
