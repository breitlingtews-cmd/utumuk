package com.utum.map.domain.vo.commom;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * @program: smartu-cloud
 * @description:
 * @author: PXP
 * @create: 2022-09-14 13:50
 */
@Getter
@Setter
public class IdVo {
    @NotNull
    String id;

}