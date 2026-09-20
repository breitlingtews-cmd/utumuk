package com.utum.inside.domain.dto;

import com.utum.inside.domain.ZkStratumDescriptionAdjustment;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author cq
 * @version 1.0
 * @date 2024/4/25
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ZkStratumDescriptionAdjustmentQuery extends ZkStratumDescriptionAdjustment {
    private String orderStr;
    private String projectId;
    private Boolean showOriginalRecords;
}
