package com.utum.common.utils;

import java.util.List;

/**
 * @创建时间 : 2024/4/29-10:35
 * @作者 : huangboran
 * @类描述 : LIST工具类
 **/
public class ListUtils {
    public static boolean isEmpty(List<?> list) {
        return list == null || list.size() == 0;
    }
}
