package com.utum.geoscene.domain;

import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkStratumDescription;
import lombok.Data;

import java.util.List;

@Data
public class GeoBoreHole extends ZkDesign  {


    private List<ZkStratumDescription> stratumDescriptions;
}
