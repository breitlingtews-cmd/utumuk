package com.utum.framework.aspectj;

import com.utum.common.annotation.UUID;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.uuid.IdUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @author : huangboran
 * @date : 2024/5/16-11:30
 * @description : uuid主键生成切面
 **/
@Aspect
@Component
@Slf4j
public class UUIDAspect {


    @Before(value = "@annotation(uuid)")
    public void boBefore(JoinPoint joinPoint, UUID uuid)
    {
        log.info("===========进入UUID生成处理Before切面=================");
        Object[] args = joinPoint.getArgs();

        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        UUID uuidp = method.getAnnotation(UUID.class);

        for (Object arg : args) {
            try {
                generateUUID(arg, uuidp.primaryKey());
            } catch (IllegalAccessException e) {
                throw new ServiceException("UUID生成失败");
            }
        }
        log.info("==============UUID生成Before切面结束===============");

    }


    private void generateUUID(Object obj, String primaryKey) throws IllegalAccessException {
        if (obj == null) {
            return;
        }
        // 反射获取对象类型
        Class<?> clazz = obj.getClass();
        Field[] fields = clazz.getDeclaredFields();
        // 设置uuid
       for (Field field : fields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                // 获取属性值
                Object fieldValue = field.get(obj);
                if (field.getType().equals(String.class) && (primaryKey.equals(fieldName)) && fieldValue == null ) {
                    field.set(obj, IdUtils.fastSimpleUUID());
                }
            }
}
}
