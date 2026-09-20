package com.utum.map.domain.model.mobile;

import lombok.Data;

/**
 * @创建时间 : 2023/7/4
 * @作者 : huangboran
 * @类描述 : 矢量几何
 **/
@Data
public class Geometry {
    private long geometryId;  // 矢量id
    private String geometryIdstr;
    private String geojson;
    private long collectionId;  // 矢量id
    private String  collectionIdstr;  // 矢量id
    private int geometryType;  // 矢量类型 点线面轨迹 1、2、3、4
    private String geometryFormationLithology;  // 调查点地层岩性
    private String geometryBaseInfo;  // 调查点基础信息
    private String geologicalStructure;  // 调查点地质构造
    private String hydrogeologicalConditions;  // 调查点水温地质条件（不良地质和特殊性土）
    private String geometrySketch;  // 素描
    private String geometryAttach;  // 图片附件
    private String geometryNote;  // 备注
    private String iconId; // 对于点的图标显示
    private int textSize;  // 文字大小
    private int lineWeight; // 线宽
    private String lineColor; // 对于线 、平面 颜色
    private String fillColor; // 对于平面
    private String geometryProperty;
}
