package com.utum.map.domain.model.mobile;

import lombok.Data;

/**
 * @创建时间 : 2023/12/8
 * @作者 : huangboran
 * @类描述 : 百度地图参数
 **/
@Data
public class TilesParam {
    private int x;
    private int y;
    private int z;
    private String qt;
    private String styles;
    private int showtext;
    private int scaler;
    private String v;
}
