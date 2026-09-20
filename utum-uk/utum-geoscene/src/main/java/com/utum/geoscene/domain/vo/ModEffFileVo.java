package com.utum.geoscene.domain.vo;

import lombok.Data;

import java.util.List;

@Data
public class ModEffFileVo {

    private List<LayerDataVo>  layerList ;
    private  String epsg;
    private String projectId;
    private  String  filePath;
}
