package com.utum.transfer.utils;

import java.lang.reflect.Field;
import java.util.Collection;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/30
 */
public class EntityCheckUtils {

    /**
     * @Description 检查一个对象的所有属性是否全都为null。这个方法通常用于在处理前验证对象是否有效或完全未初始化。
     *              方法还检查了字符串、集合和数组类型的属性是否为空。
     * @param entity 需要检查的实体对象
     * @return boolean 如果实体对象的所有属性都为null（包括空字符串、空集合、空数组），返回 true；否则返回 false。
     * @Author gjh
     * @Date 2024/4/28
     */
    public static boolean allAttributesNull(Object entity) {
        if (entity == null) {
            return false;
        }

        // 获取实体对象的所有属性
        Field[] fields = entity.getClass().getDeclaredFields();

        // 遍历所有属性，检查是否都为 null
        for (Field field : fields) {
            field.setAccessible(true); // 设置为可访问私有属性
            try {
                Object value = field.get(entity);
                if (value != null) {
                    // 检查字符串是否为空
                    if (value instanceof String && !((String) value).isEmpty()) {
                        return false;
                    }
                    // 检查集合是否为空
                    else if (value instanceof Collection && !((Collection) value).isEmpty()) {
                        return false;
                    }
                    // 检查数组是否为空
                    else if (value.getClass().isArray() && java.lang.reflect.Array.getLength(value) > 0) {
                        return false;
                    }
                }
            } catch (IllegalAccessException e) {
                e.printStackTrace();
                // 处理访问异常，您可以根据需要进行处理
            }
        }

        return true; // 所有属性都为 null
    }

    public static void setProperty(Object entity, String propertyName, Object value) {
        try {
            Field field = entity.getClass().getDeclaredField(propertyName);
            field.setAccessible(true);
            field.set(entity, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
            // 处理异常，可以选择抛出自定义异常
        }
    }
}
