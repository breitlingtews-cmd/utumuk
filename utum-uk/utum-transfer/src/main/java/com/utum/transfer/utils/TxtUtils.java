package com.utum.transfer.utils;

import com.utum.transfer.domain.dto.uk2LiZhengTxt.Uk2LiZhengTxtRowDTO;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @author cq
 * @description 导出理正txt工具类
 * @date 2024/4/30
 */
@Slf4j
public class TxtUtils {

    public static void exportTxt4LiZheng(List<Uk2LiZhengTxtRowDTO> dtoList, String type, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain; charset=GBK");
        response.setHeader("Content-Disposition", "attachment; filename=\"utumFile.txt\"");

        OutputStreamWriter writer = new OutputStreamWriter(response.getOutputStream(), "GBK");
        BufferedWriter bw = new BufferedWriter(writer, 1024);

        try {

            if (type.equals("理正9.0")) {
                //理正9.0首行
                bw.write(";#VERSION#gicad9.0");
                bw.write("\r\n"); // 显式使用Windows风格的行结束符
            }

            for (Uk2LiZhengTxtRowDTO dto : dtoList) {
                writeRow(dto, bw);
            }
            bw.flush();
        } finally {
            try {
                bw.close();
            } catch (IOException e) {
                log.error("关闭流异常", e);
            }
            try {
                writer.close();
            } catch (IOException e) {
                log.error("关闭流异常", e);
            }
        }
    }


    static void writeRow(Uk2LiZhengTxtRowDTO dto, BufferedWriter bw) throws IOException {
        if (dto == null) {
            return;
        }
        Map<Integer, String> map = dto.getMap();
        String category = dto.getCategory();
        String rowPrefix = dto.getRowPrefix();
        if (rowPrefix == null || rowPrefix.trim().isEmpty()) {
            rowPrefix = "#";
        }
        Integer max = findMax(map);
        int minColumnCount = getMinColumnCount(category, rowPrefix);
        if (minColumnCount > max) {
            max = minColumnCount;
        }
        // max 不为 -1 说明此 map 中有内容 开启新的一行
        if (max != -1) {
            bw.write(rowPrefix + category + rowPrefix);
            // 遍历单个行的所有元素 只在此循环中执行写数据操作，其他地方不允许执行写数据操作
            // null 用 "1" 跳过
            for (Integer index = 1; index <= max; index++) {
                String value = normalizeExportValue(map.get(index));
                if (index.equals(max)) {
                    bw.write(value);
                } else {
                    bw.write(value + "\t");
                }
            }
            bw.write("\r\n"); // 显式使用Windows风格的行结束符
        } else {
            return;
        }

        // 如果有子元素的接着去写
        List<Uk2LiZhengTxtRowDTO> children = dto.getChildren();
        for (Uk2LiZhengTxtRowDTO dtoChild : children) {
            writeRow(dtoChild, bw);
        }
    }


    /*
     * @author pxp
     * @Description 确定已存的index 的最大值 然后确定最大循环次数
     * @Date 2022/6/29 14:11
     **/
    static Integer findMax(Map<Integer, String> map) {
        Iterator<Integer> iterator = map.keySet().iterator();
        Integer max = -1;
        while (iterator.hasNext()) {
            Integer next = iterator.next();
            if (next > max) {
                max = next;
            }
        }
        return max;
    }

    /**
     * 理正部分数据表对列数敏感，需要补齐扩展列，避免尾部空字段被截断后导入错位。
     */
    static int getMinColumnCount(String category, String rowPrefix) {
        if ("#".equals(rowPrefix) && "ZK".equals(category)) {
            return 14;
        }
        if ("#".equals(rowPrefix) && "QY".equals(category)) {
            return 48;
        }
        if ("#".equals(rowPrefix) && "ZJ".equals(category)) {
            return 8;
        }
        if ("#".equals(rowPrefix) && "SZ".equals(category)) {
            return 18;
        }
        return -1;
    }

    private static String normalizeExportValue(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty() || "null".equalsIgnoreCase(trimmed)) {
            return "";
        }
        return trimmed;
    }
}
