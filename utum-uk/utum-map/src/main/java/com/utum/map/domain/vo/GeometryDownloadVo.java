package com.utum.map.domain.vo;

import lombok.Data;

/**
 * @创建时间 : 2023/7/12
 * @作者 : huangboran
 * @类描述 :
 **/
@Data
public class GeometryDownloadVo {
    private Integer type;
    private String filename;
    private String layerid;
}
