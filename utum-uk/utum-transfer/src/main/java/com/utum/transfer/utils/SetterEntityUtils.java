package com.utum.transfer.utils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/29
 */
public class SetterEntityUtils {
    /**
     * 调用指定对象的 setter 方法设置字段的值
     *
     * @param targetObject 目标对象
     * @param fieldName    字段名
     * @param value        要设置的值
     */
    public static void invokeSetter(Object targetObject, String fieldName, Object value) {
        // 拼接 setter 方法名
        String setterMethodName = "set" + capitalize(fieldName);

        try {
            // 获取目标对象的 Class 对象
            Class<?> targetClass = targetObject.getClass();

            // 获取 setter 方法
            Method setterMethod = findSetterMethod(targetClass, setterMethodName, value.getClass());

            // 调用 setter 方法设置字段值
            if (setterMethod != null) {
                setterMethod.invoke(targetObject, value);
            } else {
                System.out.println("Setter method not found for field: " + fieldName);
            }
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    // 辅助方法：将字段名的首字母大写，用于拼接 setter 方法名
    private static String capitalize(String fieldName) {
        return Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
    }

    // 辅助方法：查找指定的 setter 方法
    private static Method findSetterMethod(Class<?> targetClass, String setterMethodName, Class<?> valueType) {
        // 尝试找到与给定 setter 方法名和参数类型匹配的方法
        try {
            return targetClass.getMethod(setterMethodName, valueType);
        } catch (NoSuchMethodException e) {
            // 如果找不到，则打印错误消息并返回 null
            System.out.println("Setter method not found for method name: " + setterMethodName);
            return null;
        }
    }
}
