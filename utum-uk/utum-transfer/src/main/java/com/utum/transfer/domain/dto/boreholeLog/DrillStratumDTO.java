package com.utum.transfer.domain.dto.boreholeLog;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DrillStratumDTO {

    /**
     * 地层时代
     */
    private String age;

    /**
     * 地层编号
     */
    private String code;

    /**
     * 地层（土层岩层空洞覆盖物）名称
     */
    private String name;

    /**
     * 层底（土层岩层空洞覆盖物）深度
     */
    private Double depth;


    /**
     * 层顶（土层岩层空洞覆盖物）深度
     */
    private Double topDepth;

    /**
     * 描述
     */
    private String description;
    private String recoveryRatio;


}
