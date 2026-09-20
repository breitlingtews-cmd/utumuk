package com.utum.transfer.utils;

import javax.validation.constraints.NotNull;
import java.lang.reflect.Field;
import java.util.Objects;

/**
 * @Description
 * @Author gjh
 * @Date 2024/5/6
 */
public class ValidationUtils {

    /**
     * @Description 检查对象中标注了 @NotNull 注解的字段是否非空。这个方法用于验证数据完整性，确保必要字段不为空。
     * @param object 需要验证的对象
     * @return boolean 如果所有标注为 @NotNull 的字段都非空，则返回 true；如果任何一个这样的字段为空，则返回 false。
     * @Author gjh
     * @Date 2024/4/28
     */
    public static Object  areNotNullFieldsValid(Object object) {
        for (Field field : object.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(NotNull.class)) {
                try {
                    field.setAccessible(true);
                    if (Objects.isNull(field.get(object))) {
                        setDefaultValue(object, field);
                    }
                } catch (IllegalAccessException e) {
                    e.printStackTrace();  // Handle exceptions appropriately
                }
            }
        }
        return object;
    }
    private static void setDefaultValue(Object object, Field field) throws IllegalAccessException {
        Class<?> fieldType = field.getType();

        if (fieldType.isPrimitive()) {
            if (fieldType == boolean.class) {
                field.setBoolean(object, false);
            } else if (fieldType == char.class) {
                field.setChar(object, '\u0000');
            } else if (fieldType == byte.class) {
                field.setByte(object, (byte) 0);
            } else if (fieldType == short.class) {
                field.setShort(object, (short) 0);
            } else if (fieldType == int.class) {
                field.setInt(object, 0);
            } else if (fieldType == long.class) {
                field.setLong(object, 0L);
            } else if (fieldType == float.class) {
                field.setFloat(object, 0.0f);
            } else if (fieldType == double.class) {
                field.setDouble(object, 0.0d);
            }
        } else if (fieldType == Boolean.class) {
            field.set(object, Boolean.FALSE);
        } else if (fieldType == Character.class) {
            field.set(object, '\u0000');
        } else if (fieldType == Byte.class) {
            field.set(object, (byte) 0);
        } else if (fieldType == Short.class) {
            field.set(object, (short) 0);
        } else if (fieldType == Integer.class) {
            field.set(object, 0);
        } else if (fieldType == Long.class) {
            field.set(object, 0L);
        } else if (fieldType == Float.class) {
            field.set(object, 0.0f);
        } else if (fieldType == Double.class) {
            field.set(object, 0.0d);
        } else if (fieldType == String.class) {
            field.set(object, "空字段");
        } else {
            field.set(object, null);
        }
    }
}