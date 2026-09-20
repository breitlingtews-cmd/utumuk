package com.utum.common.annotation;

import java.lang.annotation.*;

/**
 * @author : huangboran
 * @date : 2025-01-07-17:11
 * @description : 自定义坐标系转换
 **/
@Target({ ElementType.PARAMETER, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CustomCoordinate {
}
