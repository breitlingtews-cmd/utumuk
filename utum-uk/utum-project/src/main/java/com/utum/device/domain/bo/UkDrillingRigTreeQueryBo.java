package com.utum.device.domain.bo;

import com.utum.common.core.domain.BaseEntity;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 钻机对象 查询参数uk_drilling_rig
 * 
 * @author huangboran
 * @date 2024-04-26
 */
@Data
public class UkDrillingRigTreeQueryBo
{
    /** 所属项目 */
    @NotNull(message = "所属项目id不能为空")
    private String belongProjectId;




}
