package com.utum.borehole.domain.vo;

import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkStratumDescription;
import lombok.Data;

import java.util.List;

@Data
public class ZkDesignAndDescriptionVo extends ZkDesign {


    private List<ZkStratumDescription> stratumDescriptionList;

}
