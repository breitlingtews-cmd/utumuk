package com.utum.borehole.domain.dto;

import com.utum.borehole.domain.ZkStratumDescription;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author cq
 * @version 1.0
 * @date 2024/4/25
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ZkStratumDescriptionQuery extends ZkStratumDescription {
    private String orderStr;
    private String projectId;
}
