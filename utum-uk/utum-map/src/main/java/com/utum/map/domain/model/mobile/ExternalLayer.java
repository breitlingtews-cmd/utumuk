package com.utum.map.domain.model.mobile;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @创建时间 : 2024/1/9
 * @作者 : huangboran
 * @类描述 : 外部图层数据,为点、线、面数据，图层id的组成方法为layerid+'-point'、layerid+'-line'、layerid+'-polygon'，用于检索mapbox图层，同理，源source的组成方法也一致
 **/
@Data
public class ExternalLayer implements Serializable {
    private Long projectid;
    private String name; //图层名称
    private int display; //图层是否显示 1 显示 0 不显示
    private String sourceid; //图源ID
    private String layerid; //图层ID
    private String point;
    private String line;
    private String polygon;
    private String geojson;
    private String crs;
    private List<String> ids;
}
