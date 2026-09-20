package com.utum.project.domain.bo;

import com.utum.common.validate.AddGroup;
import com.utum.common.validate.EditGroup;
import com.utum.common.validate.QueryGroup;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @创建时间 : 2024/4/26-15:23
 * @作者 : huangboran
 * @类描述 : 项目成员查询参数
 **/
@Data
public class UkProjectMemberBo {
    @NotNull(message = "项目id不能为空",groups = {QueryGroup.class, AddGroup.class, EditGroup.class})
    private String projectId;

    @NotNull(message = "用户id不能为空",groups = {AddGroup.class, EditGroup.class})
    private Long userId;

}
