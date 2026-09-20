package com.utum.soiltest.util;

import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 自然排序比较器
 * 将字符串中的数字部分按数值大小比较，而非字典序
 * 例如: XZK7-Y2 < XZK15-Y1 < XZK22-Y2
 *
 * @author gemini
 */
public class NaturalOrderComparator implements Comparator<String> {

    private static final NaturalOrderComparator INSTANCE = new NaturalOrderComparator();
    private static final Pattern CHUNK_PATTERN = Pattern.compile("(\\d+)|(\\D+)");

    public static NaturalOrderComparator getInstance() {
        return INSTANCE;
    }

    /**
     * 创建一个基于属性提取的自然排序 Comparator
     *
     * @param keyExtractor 从对象中提取排序字段的函数
     * @param <T>          对象类型
     * @return 排序比较器
     */
    public static <T> Comparator<T> comparing(java.util.function.Function<T, String> keyExtractor) {
        return (a, b) -> {
            String sa = keyExtractor.apply(a);
            String sb = keyExtractor.apply(b);
            return INSTANCE.compare(sa, sb);
        };
    }

    @Override
    public int compare(String s1, String s2) {
        if (s1 == null && s2 == null) return 0;
        if (s1 == null) return -1;
        if (s2 == null) return 1;

        Matcher m1 = CHUNK_PATTERN.matcher(s1);
        Matcher m2 = CHUNK_PATTERN.matcher(s2);

        while (m1.find() && m2.find()) {
            String chunk1 = m1.group();
            String chunk2 = m2.group();

            int result;
            // 如果两个都是数字块，按数值比较
            if (m1.group(1) != null && m2.group(1) != null) {
                // 去除前导零后按数值比较
                result = compareLongStrings(chunk1, chunk2);
            } else {
                // 字母块按字典序（忽略大小写）比较
                result = chunk1.compareToIgnoreCase(chunk2);
            }

            if (result != 0) {
                return result;
            }
        }

        // 如果一个字符串是另一个的前缀，较短的排在前面
        return s1.length() - s2.length();
    }

    /**
     * 比较两个数字字符串的数值大小（支持超长数字）
     */
    private int compareLongStrings(String n1, String n2) {
        // 去除前导零
        String s1 = n1.replaceFirst("^0+", "");
        String s2 = n2.replaceFirst("^0+", "");
        if (s1.isEmpty()) s1 = "0";
        if (s2.isEmpty()) s2 = "0";

        // 先比长度（位数多的数更大）
        if (s1.length() != s2.length()) {
            return s1.length() - s2.length();
        }
        // 长度相同则逐字符比较
        return s1.compareTo(s2);
    }
}
