package com.utum.map.domain.vo;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;

/**
 * @program: smartu_cloud
 * @description:
 * @author: PXP
 * @create: 2022-09-07 14:05
 */
@Getter
@Setter
public class MileageVo {


    @NotNull
    private  Long mileage;


    private  String projectId;

    @NotNull
    private ArrayList<String> lineString;

}