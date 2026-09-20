package com.utum.common.annotation;

import java.lang.annotation.*;

/**
 * @author : huangboran
 * @date : 2025-11-20-15:11
 * @description : 项目数据写权限注解（只允许项目成员拥有写权限）
 **/
@Target({ ElementType.PARAMETER, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ProjectDataWriteAuthScope {
}
