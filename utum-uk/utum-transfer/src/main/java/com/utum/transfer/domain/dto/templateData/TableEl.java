package com.utum.transfer.domain.dto.templateData;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @ClassName TableEl4Pdf
 * @Description pdf 的表信息
 * @author pxp
 * @Date 2022/7/12 9:29
 * @Version 1.0
 **/
@Getter
@Setter
public class TableEl {

    //列位置
    //从1开始，若为跨列多行，以起始为准
    private Integer index;

    //标签信息 用户自定义，要写在表头，必须要有
    private String label;

    //长度信息所占表的总长度（宽度）的百分比 所以具体数值为 0-1 之间
    private float length;

    //子元素
    private List<TableEl> childEls;

    //是否为叶子节点，如果是的话，childEls的长度必为0,且必须要有columnData
    private Boolean isLeafNode;

    //列元素信息
    //此部分信息为数据库提取而来
    //应从此部分信息中获取到 拼接sql 所需要的字符串
    private String columData;

    private Integer rowspan;

    private Integer colspan;


    //以下三条信息只有在叶子节点的时候，才会有


    /**
     *     select {sqlTable}.{sqlField},.....
     *     from
     *     {sqlTable}
     *     {sqlCondition}
      */


    //字段所在表

    private String sqlTable;

    //具体哪个字段
    //形式为 table.field 此处之后可以利用 sql拼接实现部分功能
    //例如 CONCAT(zk_stratum_description.stratumTopDepth,'-',zk_stratum_description.stratumBottomDepth)
    //AS .. 将在后面处理过程中 根据index统一加
    private String sqlField;


    //sql条件
    //也可以说是尾语句，可以为“limit 1” 也可以“where XXX = XXX”
    private String sqlCondition;

    private DataType columDataType;



}
