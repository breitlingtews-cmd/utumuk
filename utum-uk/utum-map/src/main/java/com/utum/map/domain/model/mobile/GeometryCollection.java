package com.utum.map.domain.model.mobile;

import lombok.Data;

/**
 * @创建时间 : 2023/7/4
 * @作者 : huangboran
 * @类描述 : 任务下的矢量文件夹
 **/
@Data
public class GeometryCollection {
    private long collectionId;  // 文件夹id
    private String collectionIdstr;  // 文件夹id
    private int collectionType;  // 文件夹类型 点线面轨迹 1、2、3、4
    private String collectionName;  // 文件夹名
    private String collectionProperty;  //属性模板
    private long taskId; // 采集任务id
    private String iconId;
    private int textSize;
    private int lineWeight;
    private String lineColor;
    private String fillColor;
    private int display;

}
