package com.utum.map.domain.vo;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;

/**
 * @program: smartu_cloud
 * @description:
 * @author: PXP
 * @create: 2022-09-06 10:38
 */
@Getter
@Setter
public class LineBufferVo {


    @NotNull
    private  Long lineRange;

    private  String projectId;

    @NotNull
    private ArrayList<String> lineString;

}