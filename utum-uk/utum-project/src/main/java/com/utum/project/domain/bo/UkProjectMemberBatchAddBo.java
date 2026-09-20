package com.utum.project.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @创建时间 : 2024/4/26-16:09
 * @作者 : huangboran
 * @类描述 : 项目成员新增bo
 **/
@Data
public class UkProjectMemberBatchAddBo {


    private String id;
    @NotNull(message = "项目id不能为空")
    private String projectId;
    @NotBlank(message = "用户id不能为空")
    private String userIds;

    /** 创建时间 */
    private Date createTime;

    /** 创建时间 */
    private Date updateTime;

}
