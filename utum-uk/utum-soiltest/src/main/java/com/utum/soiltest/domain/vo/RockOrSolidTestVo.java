package com.utum.soiltest.domain.vo;

import com.utum.common.annotation.Excel;
import lombok.Data;

/**
 * @author : huangboran
 * @date : 2024-08-23-17:18
 * @description : 土工试验项目成果导出
 **/
@Data
public class RockOrSolidTestVo {

    @Excel(name = "序号")
    private String number;

    /** 野外定名 */
    @Excel(name = "野外编号",cellType = Excel.ColumnType.STRING)
    private String sampingCode;

    /** 样品深度 */
    @Excel(name = "样品深度(m)",cellType = Excel.ColumnType.NUMERIC)
    private String sampingDepth;

    /** 批次试样编号 */
    @Excel(name = "试样编号",cellType = Excel.ColumnType.STRING)
    private String batchSampleNumber;

}
