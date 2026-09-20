package com.utum.common.utils.bean;

import lombok.Data;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

/**
 * @author : huangboran
 * @date : 2024-11-07-15:47
 * @description : jasper表格数据源
 **/
@Data
public class ModelTableSource {
    /**

     * 注入table组件的数据源

     */

    private JRBeanCollectionDataSource tableData;

    /**

     * 当前时间(查询时间)

     */

    private String date;

// get和set方法省略
}
