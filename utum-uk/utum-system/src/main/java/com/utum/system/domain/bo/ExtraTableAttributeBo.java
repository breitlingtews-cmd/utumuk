package com.utum.system.domain.bo;

import com.utum.common.annotation.Excel;
import com.utum.common.validate.AddGroup;
import com.utum.common.validate.EditGroup;
import com.utum.common.validate.QueryGroup;
import lombok.Data;

import javax.management.Query;
import javax.validation.constraints.NotBlank;

/**
 * @author : huangboran
 * @date : 2024/5/16-17:31
 * @description : 表额外属性查询参数
 **/
@Data
public class ExtraTableAttributeBo {

    @NotBlank(message = "扩展表id不能为空", groups = {QueryGroup.class, AddGroup.class, EditGroup.class})
    private String tableId;
    private String tableName;
    private String id;
    /** 属性类型 1 String 2 Number */
    private Integer type;
    /** 属性名 */
    private String name;
    /** 属性描述 */
    private String description;

}
