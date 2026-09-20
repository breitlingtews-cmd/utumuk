package com.utum.transfer.domain.dto.templateData;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @ClassName Template
 * @Description 总的template类
 * @author pxp
 * @Date 2022/7/12 10:44
 * @Version 1.0
 **/
@Getter
@Setter
public class Template {

    //文件标题
    private String title;

    //标题字体大小
    private Integer titleFontSize;

    //标题字体
    private String titleFont;

    //首行
    private List<Row> startRow;

    //尾行
    private List<Row> endRow;

    //主体table
    private Table table;

    //"excel" "pdf-A4" "pdf-A4-90"
    private String templateType;



}
