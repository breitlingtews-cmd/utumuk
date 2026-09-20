package com.utum.stratum.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @创建时间 : 2024/4/26-14:10
 * @作者 : huangboran
 * @类描述 : 标准层迁移复制
 **/
@Data
public class CopyStandardStratumBo {
    // 钻机来源项目
    @NotNull(message = "标准层迁移来源项目不能为空")
    private String fromProjectId;
    // 钻机目标项目
    @NotNull(message = "标准层迁移目标项目不能为空")
    private String toProjectId;
}
