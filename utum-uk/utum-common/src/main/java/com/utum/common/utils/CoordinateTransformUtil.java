package com.utum.common.utils;

import com.utum.common.utils.bean.TransformParams;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.HashMap;

/**
 * @author : huangboran
 * @date : 2025-01-07-11:33
 * @description : 坐标转换
 **/
@Slf4j
public class CoordinateTransformUtil {
    //自定义坐标系
    public static final HashMap<Integer, TransformParams> DIY_COORDINATION = new HashMap<>();

    static {
        //广州2000坐标系
//        TransformParams Guangzhou_2000 = new TransformParams(1,900914,38385505.8327564,2329985.61086206,-0.0048290840837134,1.00004501375443);
        TransformParams Guangzhou_2000 = new TransformParams(1,900914,38385503.312413,2329987.303514,-0.00484144253360264066,1.000040053834);
//        Guangzhou_2000.fourParamsTransform(BigDecimal.valueOf(58899.200),BigDecimal.valueOf(201847.659));
//        Guangzhou_2000.fourParamsTransform(BigDecimal.valueOf(38977.896),BigDecimal.valueOf(237625.567));
//        Guangzhou_2000.fourParamsTransform(BigDecimal.valueOf(35204.846),BigDecimal.valueOf(226216.688));
//        Guangzhou_2000.fourParamsTransform(BigDecimal.valueOf(67115.444),BigDecimal.valueOf(190151.553));
//        Guangzhou_2000.fourParamsTransform(BigDecimal.valueOf(46402.500),BigDecimal.valueOf(262930.644));
        DIY_COORDINATION.put(900914,Guangzhou_2000);
    }

    public static void init(){
        log.info("坐标系转换工具初始化");
    }

}
