package com.utum.map.domain.vo.commom;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * @program: smartu-cloud
 * @description:
 * @author: PXP
 * @create: 2022-09-16 16:09
 */
@Setter
@Getter
public class LongIdVo {
    @NotNull
    private  String projectId;
}