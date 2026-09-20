package com.utum.transfer.domain.dto.templateData;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @ClassName Row
 * @Description TODO 单一行信息 ，存在与 table 之外，可能出现在table的上面 ，或者文件尾部
 * @author pxp
 * @Date 2022/7/12 9:20
 * @Version 1.0
 **/
@Getter
@Setter
public class Row {

    private Integer size;

    private List<SingleNode> childNode;

    //单一行元素是在头部还是在尾部 0代表头部 1代表尾部
    private Integer startOrEnd;

    private Integer rowTitleFontSize;

    private String rowTitleFont;


    private Integer rowDataFontSize;

    private String rowDataFont;

}
