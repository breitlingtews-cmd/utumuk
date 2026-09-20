package com.utum.borehole.domain.dto;

import com.utum.borehole.domain.ZkMeasure;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author cq
 * @version 1.0
 * @date 2024/4/25
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ZkMeasureQuery extends ZkMeasure {
    private String orderStr;
    private String projectId;
}
