package com.utum.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义导入Excel多名称匹配注解
 * 
 * @author utum
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ExcelImport
{
    /**
     * 导入时在excel中匹配的多个名称
     */
    public String[] names();
} 