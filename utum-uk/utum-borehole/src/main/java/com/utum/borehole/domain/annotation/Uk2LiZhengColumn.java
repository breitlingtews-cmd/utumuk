package com.utum.borehole.domain.annotation;

import java.lang.annotation.*;

/**
 * @author cq
 * @Description: 实体与理正字段对应关系
 * @date 2024/4/29
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.ANNOTATION_TYPE})
public @interface Uk2LiZhengColumn {
    // 这个属性暂时没用，设计之初是为了和理正字段作对照
    String value() default "";

    int index() default -1;

    //是否需要程序处理
    boolean needProgram() default false;

    //是否为日期处理
    boolean needHandleDate() default false;

}
