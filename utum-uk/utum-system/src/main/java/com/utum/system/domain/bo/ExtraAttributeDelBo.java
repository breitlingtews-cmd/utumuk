package com.utum.system.domain.bo;

import com.utum.common.validate.AddGroup;
import com.utum.common.validate.EditGroup;
import com.utum.common.validate.QueryGroup;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author : huangboran
 * @date : 2024/5/16-17:59
 * @description : 扩展属性删除
 **/
@Data
public class ExtraAttributeDelBo {
    @NotBlank(message = "扩展表id不能为空", groups = {QueryGroup.class, AddGroup.class, EditGroup.class})
    private String tableId;
    private String tableName;
    private String[] ids;
}
