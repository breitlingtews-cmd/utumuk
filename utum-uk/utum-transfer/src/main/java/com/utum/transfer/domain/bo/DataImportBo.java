package com.utum.transfer.domain.bo;

import com.utum.common.annotation.Excel;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/28
 */
@Data
public class DataImportBo {
    /**
     * 导入类型 如理正8.5 理正9.0
     */
    @NotNull(message = "导入类型必填")
    private String type;

    /**
     * 项目id
     */
    @NotNull(message = "项目ID必填")
    private String projectId;

    /**
     * epsg坐标值
     */
    private Integer epsg;

}
