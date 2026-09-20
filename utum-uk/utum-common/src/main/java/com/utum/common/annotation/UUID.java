package com.utum.common.annotation;

import java.lang.annotation.*;

/**
 * @author : huangboran
 * @date : 2024/5/16-11:28
 * @description : 主键uuid生成
 **/
@Target({ ElementType.PARAMETER, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface UUID {

    public String primaryKey() default "id";
}
