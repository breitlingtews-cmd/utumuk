package com.utum.transfer.domain.dto.templateData;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @ClassName Table
 * @Description TODO 表对象
 * @author pxp
 * @Date 2022/7/12 11:24
 * @Version 1.0
 **/
@Getter
@Setter
public class Table {

    //pdf 用的宽度
    private Float length;

    //表头内容
    private List<TableEl> tableElList;

    //表头字体大小
    private Integer tableTitleFontSize;

    //表头字体
    private String tableTitleFont;

    //表数据字体大小
    private Integer tableDataFontSize;

    //表数据字体
    private String tableDataFont;

    //叶子节点总数
    private Integer leafCount;

    //表头总深度，也就是这个表头共有几行
    private Integer titleMaxDepth;

    //from 后面的条件
    private String conditionF;

    //where 后面的条件
    private String conditionW;

    private String pre;


    /**
     * 预处理sql
     * 2022年8月3日
     * 目的：获取合并行的具体行数
     * 主要解决：分组显示数据时，组员数据的条数不清楚的问题
     */
    public String pretreatmentSql;


    public Table(Float length, List<TableEl> tableElList, Integer tableTitleFontSize, String tableTitleFont, Integer tableDataFontSize, String tableDataFont, Integer leafCount, Integer titleMaxDepth, String conditionF, String conditionW) {
        this.length = length;
        this.tableElList = tableElList;
        this.tableTitleFontSize = tableTitleFontSize;
        this.tableTitleFont = tableTitleFont;
        this.tableDataFontSize = tableDataFontSize;
        this.tableDataFont = tableDataFont;
        this.leafCount = leafCount;
        this.titleMaxDepth = titleMaxDepth;
        this.conditionF = conditionF;
        this.conditionW = conditionW;
    }

    public Table() {
    }
}
