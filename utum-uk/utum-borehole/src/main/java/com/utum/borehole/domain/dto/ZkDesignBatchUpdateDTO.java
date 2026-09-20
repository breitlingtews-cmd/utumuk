package com.utum.borehole.domain.dto;

import com.utum.borehole.domain.ZkDesign;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;


@Data
public class ZkDesignBatchUpdateDTO {

    @NotNull(message = "更新字段不能为空")
    private ZkDesign updateData;
    @NotNull(message = "更新钻孔不能为空")
    private ArrayList<String> drillHoleIds;
    @NotNull(message = "项目不能为空")
    private String projectId;
}
