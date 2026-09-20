package com.utum.transfer.domain.dto.drillingExplorationCatalog;

import lombok.Getter;
import lombok.Setter;

import java.awt.*;

/**
 * @ClassName TableTitleCell4pdf
 * @Description TODO
 * @author pxp
 * @Date 2022/7/13 9:42
 * @Version 1.0
 **/

@Getter
@Setter
public class TableTitleCell4Excel {

   private Integer depth;

   //
   private Integer index;

   private Float border;
   private String content;
   private Font font;
   private Integer rowspan;
   private Integer colspan;

   private Boolean isLeft;
   private Boolean isRight;

    public TableTitleCell4Excel(Integer depth, Integer index, String content, Integer rowspan, Integer colspan) {

        this.index = index;
        this.depth = depth;
        this.content = content;
        this.rowspan = rowspan;
        this.colspan = colspan;
    }

    public TableTitleCell4Excel() {
    }
}
