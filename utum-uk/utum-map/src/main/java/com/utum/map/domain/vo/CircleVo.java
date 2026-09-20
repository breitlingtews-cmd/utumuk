package com.utum.map.domain.vo;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * @program: smartu_cloud
 * @description:
 * @author: PXP
 * @create: 2022-09-02 18:24
 */
@Getter
@Setter
public class CircleVo {

    private  String projectId;

    @NotNull
    private  String point;

    @NotNull
    private  Long radius;

    public String getParamForPostGis(){

        JSONArray array = JSON.parseArray(point);
        StringBuilder param = new StringBuilder();

        param.append("POINT("+array.get(0)+"  "+array.get(1) +")");

        return  param.toString();
    }
}