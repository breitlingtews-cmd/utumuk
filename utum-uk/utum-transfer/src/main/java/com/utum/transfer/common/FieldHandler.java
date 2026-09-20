package com.utum.transfer.common;

import com.utum.borehole.domain.ZkInsituTest;
import com.utum.borehole.domain.annotation.Uk2LiZhengColumn;
import com.utum.borehole.domain.annotation.Uk2LiZhengDTColumn;
import com.utum.common.exception.base.BaseException;
import com.utum.transfer.domain.dto.uk2LiZhengTxt.Uk2LiZhengTxtRowDTO;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * @author cq
 * @description 理正字段处理
 * @date 2024/4/30
 */
@Component
public class FieldHandler {
    /**
     * 处理对象中的字段，将字段信息映射到一个Map中。
     *
     * @param obj                 需要处理的对象。如果对象为null，则方法直接返回。
     * @param uk2LiZhengTxtRowDTO 包含映射关系的DTO，用于存储处理结果。
     */
    public void handleObj(Object obj, Uk2LiZhengTxtRowDTO uk2LiZhengTxtRowDTO) {
        if (obj == null) {
            return;
        }
        Map<Integer, String> map = uk2LiZhengTxtRowDTO.getMap();

        Class<?> cla = obj.getClass();
        Field[] fields = cla.getDeclaredFields();

        for (Field field : fields) {
            //检查字段是否注解了Uk2LiZhengColumn，如果是则进行处理
            if (field.isAnnotationPresent(Uk2LiZhengColumn.class)) {
                field.setAccessible(true); // 提高对private字段的访问性
                Uk2LiZhengColumn annotation = field.getAnnotation(Uk2LiZhengColumn.class);

                //获取字段值
                Object fieldValue;
                try {
                    fieldValue = field.get(obj);
                } catch (IllegalAccessException e) {
                    throw new BaseException("字段映射错误");
                }
                String value = normalizeExportString(fieldValue != null ? fieldValue.toString() : null);

                //判断是否需要程序介入处理字段值
                if (annotation.needProgram()) {
                    //需要程序介入处理时，调用相应方法处理
                    handleNeedProgram(annotation, value, uk2LiZhengTxtRowDTO, obj);
                } else {
                    //不需要程序介入处理时，直接将值映射到map中
                    map.put(annotation.index(), value);
                }
            }
        }
    }

    /**
     * @Description: 处理需要程序介入的字段
     * @author cq
     * @date 2024/4/30
     */
    public void handleNeedProgram(Uk2LiZhengColumn annotation, String value, Uk2LiZhengTxtRowDTO uk2LiZhengTxtRowDTO, Object obj) {
        // 获取map
        Map<Integer, String> map = uk2LiZhengTxtRowDTO.getMap();
        // 获取类别
        String category = uk2LiZhengTxtRowDTO.getCategory();
        value = normalizeExportString(value);

        if (value == null) {
            map.put(annotation.index(), null);
            return;
        }

        //程序处理 日期转化为 yyyy.M.d
        //判别标识 needHandleDate 为true
        //备注： yyyy.M.d  yyyy若大写YYYY则为 weekYear d若大写D为 当前日为当前年的第几天
        if (annotation.needHandleDate()) {
            // 解析字符串回LocalDateTime对象
            LocalDateTime dateTime = LocalDateTime.parse(value, DateTimeFormatter.ISO_LOCAL_DATE_TIME);

            // 定义新的日期格式
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.M.d");

            // 格式化日期
            String formattedDate = dateTime.format(formatter);
            map.put(annotation.index(), formattedDate);
            return;
        }

        //程序计算地层厚度 此时 value为地层顶深 需要取到地层底深 然后做运算
        //判别标识 category == “TC” index == 3
        if (category.equals("TC") && annotation.index() == 3) {
            Double top = Double.valueOf(value);
            Double bottom = (Double) getFieldValueByName(obj, "stratumBottomDepth");

            Double thickness = bottom - top;

            // 使用 DecimalFormat 直接在这里格式化厚度
            DecimalFormat decimalFormat = new DecimalFormat("#.00");
            String formattedThickness = decimalFormat.format(thickness); // 格式化厚度保留两位小数

            map.put(annotation.index(), formattedThickness);
            return;
        }

        //程序处理 地层编号处理 uk数据库中 value为 n-n-n 的形式，目的将其处理为 三个n 填到 4，5，6 中
        //判别标识 category == "TC" index == 4
        if (category.equals("TC") && annotation.index() == 4) {
            String[] split = value.split("-");
            for (int i = 0; i < split.length; i++) {
                String s = split[i];
                map.put(annotation.index() + i, s);
            }
            return;
        }

        //程序处理 取土类型处理 uk数据库中 取土类型依照字典分为“原状样”，“扰动样”，“砂样” 理正此字段仅分为0原状土样，1扰动土样
        //判别标识 category == “QY” index == 5
        if (category.equals("QY") && annotation.index() == 5) {
            if (("扰动样").equals(value)) {
                map.put(annotation.index(), "1");
            } else {
                map.put(annotation.index(), "0");
            }
        }

        //取样长度
        if (category.equals("QY") && annotation.index() == 4) {
            Object topDepth = getFieldValueByName(obj, "topDepth");
            Object bottomDepth = getFieldValueByName(obj, "bottomDepth");
            if (topDepth != null&&bottomDepth!=null) {
                // 将获取到的值转换为Double类型
                Double top = (Double) topDepth;
                Double bottom = (Double) bottomDepth;
                // 计算深度差，并将结果转换为字符串后存入map
                BigDecimal bottomB = new BigDecimal(String.valueOf(bottom));
                BigDecimal topB = new BigDecimal(String.valueOf(top));
                BigDecimal result =bottomB.subtract(topB);
                map.put(annotation.index(), result.toPlainString());
            } else {
                map.put(annotation.index(), null);
            }
        }

        //取样 -岩样 取样长度
        if (category.equals("YY") && annotation.index() == 4) {
            Object topDepth = getFieldValueByName(obj, "topDepth");
            Object bottomDepth = getFieldValueByName(obj, "bottomDepth");
            if (topDepth != null&&bottomDepth!=null) {
                // 将获取到的值转换为Double类型
                Double top = (Double) topDepth;
                Double bottom = (Double) bottomDepth;
                // 计算深度差，并将结果转换为字符串后存入map
                BigDecimal bottomB = new BigDecimal(String.valueOf(bottom));
                BigDecimal topB = new BigDecimal(String.valueOf(top));
                BigDecimal result =bottomB.subtract(topB);
                map.put(annotation.index(), result.toPlainString());
            } else {
                map.put(annotation.index(), null);
            }
        }

        //程序处理 地下水位处理 uk数据库中 取水类型依照字典分为“潜水”，“上层滞水”，“承压水”，“地表水” 理正此字段仅分为1上层滞水 2潜水 3承压水
        //判别标识 category == “SW” index == 2
        if (category.equals("SW") && annotation.index() == 2) {
            if (("上层滞水").equals(value)) {
                map.put(annotation.index(), "1");
            } else if (("潜水").equals(value)) {
                map.put(annotation.index(), "2");
            } else {
                map.put(annotation.index(), "3");
            }
        }

        // 地下水位-参与否 默认1
        if (category.equals("SW") && annotation.index() == 8) {
            map.put(annotation.index(), "1");
        }


        //标贯类型
        if (category.equals("BG") && annotation.index() == 2) {
            map.put(annotation.index(), "1");
            return;
        }
        //标贯特征值默认0
        if (category.equals("BG") && annotation.index() == 3) {
            map.put(annotation.index(), "0");
            return;
        }
        //标贯参与否默认1
        if (category.equals("BG") && annotation.index() == 11) {
            map.put(annotation.index(), "1");
            return;
        }

        // 钻孔基本信息-校对（默认管理员）
        if (category.equals("ZK") && annotation.index() == 12) {
            map.put(annotation.index(), "管理员");
            return;
        }


        //标贯的一阵击数的长度（m） 必须填    动探不需要填
        //标贯，总击数小于50时，底深为顶深+0.3，总击数大于50时，底深为手动记录，贯入深度是底深减去顶深。
        if (category.equals("BG") && annotation.index() == 5) {
            // 尝试获取"totalBlowCount"字段的值
            Object totalBlowCount = getFieldValueByName(obj, "totalBlowCount");
            if (totalBlowCount != null) {
                // 将获取到的值转换为Long类型
                Integer blowCount = (Integer) totalBlowCount;
                // 如果blowCount小于50，则在map中设置该索引对应的值为"0.3"
                if (blowCount < 50) {
                    map.put(annotation.index(), "0.3");
                } else {
                    // 将value转换为Double类型
                    Double bottom = Double.valueOf(value);
                    // 尝试获取"topDepth"字段的值
                    Object topDepth = getFieldValueByName(obj, "topDepth");
                    if (topDepth != null) {
                        // 将获取到的值转换为Double类型
                        Double top = (Double) topDepth;
                        // 计算深度差，并将结果转换为字符串后存入map
                        BigDecimal bottomB = new BigDecimal(String.valueOf(bottom));
                        BigDecimal topB = new BigDecimal(String.valueOf(top));
                        BigDecimal result =bottomB.subtract(topB);
                        map.put(annotation.index(), result.toPlainString());
                    }
                }
            }
        }


        //标贯-试验底深度
        //标贯，试验底深度
        if (category.equals("BG") && annotation.index() == 1) {
            // 尝试获取"topDepth"字段的值
            Object bottomDepth = getFieldValueByName(obj, "bottomDepth");
            if (bottomDepth != null) {
                // 将获取到的值转换为Long类型
                Double bottomDepthD = (Double) bottomDepth;
                BigDecimal bottomDepthDB = new BigDecimal(String.valueOf(bottomDepthD));
                map.put(annotation.index(), bottomDepthDB.toPlainString());
            } else {
                map.put(annotation.index(), "0.3");
            }
        }


        //标贯-杆长
        //标贯，顶深度（topDepth）+2.3米
        if (category.equals("BG") && annotation.index() == 4) {
            // 尝试获取"topDepth"字段的值
            Object bottomDepth = getFieldValueByName(obj, "bottomDepth");
            if (bottomDepth != null) {
                // 将获取到的值转换为Long类型
                Double bottomDepthD = (Double) bottomDepth;
                BigDecimal bottomDepthDB = new BigDecimal(String.valueOf(bottomDepthD));
                BigDecimal offSet = new BigDecimal("2.3");
                BigDecimal offSet2 = new BigDecimal("0.3");
                BigDecimal result =bottomDepthDB.subtract(offSet2).add(offSet);
                map.put(annotation.index(), result.toPlainString());
            } else {
                map.put(annotation.index(), "2.0");
            }
        }
    }


    /**
     * @param obj       要从中获取字段值的对象，可以是任意类型的对象。
     * @param fieldName 想要获取其值的字段名。
     * @return 返回字段的值，如果对象或字段名为空、字段不存在或无法访问，则返回null。
     * @Description: 根据字段名从对象中获取字段的值。
     * @author cq
     * @date 2024/4/30
     */
    public Object getFieldValueByName(Object obj, String fieldName) {
        if (obj == null || fieldName == null || fieldName.isEmpty()) {
            return null;
        }

        try {
            // 获取对象的类
            Class<?> clazz = obj.getClass();

            // 获取指定字段
            Field field = clazz.getDeclaredField(fieldName);

            // 确保该字段可访问，即使它是私有的
            field.setAccessible(true);

            // 返回字段的值
            return field.get(obj);
        } catch (NoSuchFieldException e) {
            System.out.println("Field '" + fieldName + "' not found on object of type " + obj.getClass().getName());
        } catch (IllegalAccessException e) {
            System.out.println("Illegal access to field '" + fieldName + "'");
        }
        // 如果出现异常或字段不存在，返回null
        return null;
    }

    /**
     * 处理DT类型数据的映射。
     * 将ZkInsituTest实例中的字段值映射到Uk2LiZhengTxtRowDTO的map中。
     * 对于注解了Uk2LiZhengDTColumn的字段，根据注解配置决定是否需要程序介入处理字段值。
     *
     * @param zkInsituTest  ZkInsituTest实例，包含需要映射的字段。
     * @param insituTestDto Uk2LiZhengTxtRowDTO实例，用于存放映射后的数据。
     * @author cq
     * @date 2024/4/30
     */
    public void handleDT(ZkInsituTest zkInsituTest, Uk2LiZhengTxtRowDTO insituTestDto) {
        Map<Integer, String> map = insituTestDto.getMap();
        Field[] fields = zkInsituTest.getClass().getDeclaredFields();
        for (Field field : fields) {
            //检查字段是否注解了Uk2LiZhengDTColumn，如果是则进行处理
            if (field.isAnnotationPresent(Uk2LiZhengDTColumn.class)) {
                field.setAccessible(true); // 提高对private字段的访问性
                Uk2LiZhengDTColumn annotation = field.getAnnotation(Uk2LiZhengDTColumn.class);

                //获取字段值
                Object fieldValue;
                try {
                    fieldValue = field.get(zkInsituTest);
                } catch (IllegalAccessException e) {
                    throw new BaseException("字段映射错误");
                }
                String value = normalizeExportString(fieldValue != null ? fieldValue.toString() : null);

                //判断是否需要程序介入处理字段值
                if (annotation.needProgram()) {
                    //需要程序介入处理时，调用相应方法处理
                    handleDTNeedProgram(annotation, value, insituTestDto, zkInsituTest);
                } else {
                    //不需要程序介入处理时，直接将值映射到map中
                    map.put(annotation.index(), value);
                }
            }
        }
    }


    /**
     * @Description: 处理动探试验中需要程序介入的字段
     * @author cq
     * @date 2024/4/30
     */
    void handleDTNeedProgram(Uk2LiZhengDTColumn annotation, String value, Uk2LiZhengTxtRowDTO uk2LiZhengTxtRowDTO, ZkInsituTest insituTest) {
        // 获取map
        Map<Integer, String> map = uk2LiZhengTxtRowDTO.getMap();
        // 获取类别
        String category = uk2LiZhengTxtRowDTO.getCategory();
        value = normalizeExportString(value);
        //程序处理 动探类型处理 uk数据库 原位实验分为“标贯” “动探-轻型” “动探-重型” “动探-超重型” 后三者需要转为 1，2，3
        //判别标识 category == “DT” index == 2
        if (category.equals("DT") && annotation.index() == 2) {
            String dtlx = "1";
            switch (value) {
                case "动探-轻型":
                    dtlx = "1";
                    break;
                case "动探-重型":
                    dtlx = "2";
                    break;
                case "动探-超重型":
                    dtlx = "3";
                    break;
            }
            map.put(annotation.index(), dtlx);
            return;
        }

        // 动探-特征值
        if (category.equals("DT") && annotation.index() == 8) {
            map.put(annotation.index(), "0");

        }
        // 参与否 默认1
        if (category.equals("DT") && annotation.index() == 9) {
            map.put(annotation.index(), "1");

        }
        // 动探 - 杆长
        // 底深 + 2.0米
        if (category.equals("DT") && annotation.index() == 3) {
            Double bottomDepth = insituTest.getBottomDepth();
            if (bottomDepth != null) {
                // 将获取到的值转换为Long类型
                BigDecimal bottomDepthDB = new BigDecimal(String.valueOf(bottomDepth));
                BigDecimal offSet = new BigDecimal("2.0");
                BigDecimal result =bottomDepthDB.add(offSet);
                map.put(annotation.index(), result.toPlainString());
            } else {
                map.put(annotation.index(), "2.0");
            }

        }
        if (category.equals("DT") && annotation.index() == 4) {
            Double bottomDepthD = insituTest.getBottomDepth();
            Double topDepthD = insituTest.getTopDepth();
            BigDecimal bottomDepthDB = new BigDecimal(String.valueOf(bottomDepthD));
            BigDecimal topDepthDB = new BigDecimal(String.valueOf(topDepthD));
            BigDecimal result =bottomDepthDB.subtract(topDepthDB);
            map.put(annotation.index(), result.toPlainString());
        }

    }

    private String normalizeExportString(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty() || "null".equalsIgnoreCase(trimmed)) {
            return null;
        }
        return trimmed;
    }


}
