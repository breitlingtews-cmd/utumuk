package com.utum.common.annotation;

import com.utum.common.enums.ExtraType;

import java.lang.annotation.*;

/**
 * @创建时间 : 2024/4/24-19:17
 * @作者 : huangboran
 * @类描述 : 表扩展注解
 **/
@Target({ ElementType.PARAMETER, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ExtraField {

    /**
     * 扩展表名
     */
    public String table() default "";
    public String primaryKey() default "id";
    /**
     * 默认操作
     */
    public ExtraType extraType() default ExtraType.QUERY;

}
