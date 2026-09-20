package com.utum.borehole.domain.annotation;

import java.lang.annotation.*;

/**
 * @author cq
 * @Description: 动探与理正字段对应关系
 * @date 2024/4/29
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.ANNOTATION_TYPE})
public @interface Uk2LiZhengDTColumn {
    String value() default "";

    int index() default -1;

    //是否需要程序处理
    boolean needProgram() default false;

    //是否为日期处理
    boolean needHandleDate() default false;
}
