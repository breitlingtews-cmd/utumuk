package com.utum.framework.aspectj;

import com.utum.common.annotation.ExtraField;
import com.utum.common.annotation.IncludeTime;
import com.utum.common.enums.ExtraType;
import com.utum.common.enums.TimeType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @创建时间 : 2024/4/25-10:28
 * @作者 : huangboran
 * @类描述 : 参数自动插入更新创建时间(支持一层父类)
 **/
@Aspect
@Component
@Slf4j
public class IncludeTimeAspect {

    /**
     * 处理请求前执行
     */
    @Before(value = "@annotation(includeTime)")
    public void boBefore(JoinPoint joinPoint, IncludeTime includeTime)
    {
        log.info("===========进入时间处理Before切面=================");
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            try {
                updateTimestampFields(arg, includeTime.type());
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        log.info("==============时间处理Before切面结束===============");

    }

    /**
     *
     * <p>描述: 更新时间属性</p>
     * @author huangboran
     * @date 2024-04-25 10:41:00
     * @param obj
       type
     * @return void
     **/
    private void updateTimestampFields(Object obj, TimeType type) throws IllegalAccessException {
        if (obj == null) {
            return;
        }
        // 反射获取对象类型
        Class<?> clazz = obj.getClass();
        Class<?> superclass = clazz.getSuperclass();
        Field[] superfields = superclass!=null? superclass.getDeclaredFields():null;
        Field[] fields = clazz.getDeclaredFields();
        // 更新创建和更新时间
        if(type == TimeType.ALL){
            for (Field field : fields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                if (field.getType().equals(Date.class) && ("createTime".equals(fieldName)||"updateTime".equals(fieldName)) ) {
                    field.set(obj, new Date());
                }
                if (field.getType().equals(LocalDateTime.class) && ("createTime".equals(fieldName)||"updateTime".equals(fieldName)) ) {
                    field.set(obj, LocalDateTime.now());
                }
            }
            //父类
            if(superfields!=null){
                for (Field field : superfields) {
                    field.setAccessible(true);
                    String fieldName = field.getName();
                    if (field.getType().equals(Date.class) && ("createTime".equals(fieldName)||"updateTime".equals(fieldName)) ) {
                        field.set(obj, new Date());
                    }

                    if (field.getType().equals(LocalDateTime.class) && ("createTime".equals(fieldName)||"updateTime".equals(fieldName)) ) {
                        field.set(obj, LocalDateTime.now());
                    }
                }
            }

        }

        if(type == TimeType.CREATETIME){
            for (Field field : fields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                if (field.getType().equals(Date.class) && "createTime".equals(fieldName) ) {
                    field.set(obj, new Date());
                }
                if (field.getType().equals(LocalDateTime.class) && ("createTime".equals(fieldName)) ) {
                    field.set(obj, LocalDateTime.now());
                }
            }
            if(superfields!=null){
            for (Field field : superfields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                if (field.getType().equals(Date.class) && "createTime".equals(fieldName) ) {
                    field.set(obj, new Date());
                }
                if (field.getType().equals(LocalDateTime.class) && ("createTime".equals(fieldName))) {
                    field.set(obj, LocalDateTime.now());
                }
            }
            }
        }

        if(type == TimeType.UPDATETIME){
            for (Field field : fields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                if (field.getType().equals(Date.class) && "updateTime".equals(fieldName) ) {
                    field.set(obj, new Date());
                }
                if (field.getType().equals(LocalDateTime.class) && ("updateTime".equals(fieldName))) {
                    field.set(obj, LocalDateTime.now());
                }
            }
            if(superfields!=null){
            for (Field field : superfields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                if (field.getType().equals(Date.class) && "updateTime".equals(fieldName) ) {
                    field.set(obj, new Date());
                }
                if (field.getType().equals(LocalDateTime.class) && "updateTime".equals(fieldName) ) {
                    field.set(obj,  LocalDateTime.now());
                }
            }
            }
        }

    }
}
