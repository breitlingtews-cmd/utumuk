package com.utum.transfer.domain.dto.templateData;

import lombok.Getter;
import lombok.Setter;

/**
 * @ClassName Node4TableTitle
 * @Description TODO 单一元素信息
 * @author pxp
 * @Date 2022/7/12 9:08
 * @Version 1.0
 **/
@Getter
@Setter
public class SingleNode {

    //实际值 从数据库中提取
    private String value;

    //标签名称 用户自定义
    private String label;

    //label所占长度
    private Float labelLength;

    //data所占长度
    private Float dataLength;

    //元素类型
    private DataType dataType;

    /**
     *     select {sqlTable}.{sqlField},.....
     *     from
     *     {sqlTable}
     *     {sqlCondition}
     */


    //字段所在表
    private String sqlTable;

    //具体哪个字段
    private String sqlField;

    //sql条件
    //也可以说是尾语句，可以为“limit 1” 也可以“where XXX == XXX”
    private String sqlCondition;

    private DataType columDataType;
}
