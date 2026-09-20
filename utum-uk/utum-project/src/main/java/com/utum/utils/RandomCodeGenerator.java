package com.utum.utils;

import java.util.Random;

public class RandomCodeGenerator {

    public static String generateCode() {
        Random random = new Random();

        // 生成前两位大写字母（A-Z）
        char first = (char) ('A' + random.nextInt(26));
        char second = (char) ('A' + random.nextInt(26));

        // 生成后两位数字（00-99）
        int number = random.nextInt(100); // 0~99
        String numPart = String.format("%02d", number); // 保证两位，不足补0

        return "" + first + second + numPart;
    }
}

