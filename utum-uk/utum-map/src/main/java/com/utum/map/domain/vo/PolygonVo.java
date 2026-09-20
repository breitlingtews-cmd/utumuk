package com.utum.map.domain.vo;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;

/**
 * @program: smartu_cloud
 * @description:
 * @author: PXP
 * @create: 2022-09-05 14:29
 */

@Getter
@Setter
public class PolygonVo {


    private  String projectId;

    @NotNull
    private ArrayList<String> polygon;


//    POLYGON ((0 0, 10 0, 10 10, 0 10, 0 0))
    public String getPolygonParam(){
            StringBuilder param =  new StringBuilder("POLYGON ((");
        for (int i = 0; i < polygon.size(); i++) {

            if (i%2!=0){

                if (i==polygon.size()-1){
                    param.append(polygon.get(i));
                }else {
                    param.append(polygon.get(i)+",");
                }
            }else {
                param.append(polygon.get(i)+" ");
            }

        }
        param.append("))");

        return param.toString();
    }
}