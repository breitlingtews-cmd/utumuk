package com.utum.web.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author : huangboran
 * @date : 2024/5/27-17:44
 * @description : 离线数据同步Bean
 **/
@Data
public class OfflineOperationRVO {

    @NotNull(message = "项目Id不能为空")
    private String projectId;
    @NotNull(message = "数据Id不能为空")
    private String id;
    @NotNull(message = "数据表不能为空")
    private String tableName;
    @NotNull(message = "数据操作类型不能为空")
    private String operationType;
    @NotNull(message = "数据状态不能为空")
    private String state;
//    @NotNull(message = "数据不能为空")
    private Object data;
}
