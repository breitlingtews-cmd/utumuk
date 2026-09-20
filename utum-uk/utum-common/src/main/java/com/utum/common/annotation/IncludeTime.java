package com.utum.common.annotation;

import com.utum.common.enums.ExtraType;
import com.utum.common.enums.TimeType;

import java.lang.annotation.*;

/**
 * @创建时间 : 2024/4/24-19:17
 * @作者 : huangboran
 * @类描述 : 表更新或创建时间注解
 **/
@Target({ ElementType.PARAMETER, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface IncludeTime {


    /**
     * 默认操作
     */
    public TimeType type() default TimeType.ALL;

}
