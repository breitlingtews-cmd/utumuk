package com.utum.framework.aspectj;

import com.utum.common.annotation.CustomCoordinate;
import com.utum.common.annotation.IncludeTime;
import com.utum.common.enums.TimeType;
import com.utum.common.utils.CoordinateTransformUtil;
import com.utum.common.utils.bean.TransformParams;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @创建时间 : 2024/4/25-10:28
 * @作者 : huangboran
 * @类描述 : 自定义坐标系坐标转换默认4326
 **/
@Aspect
@Component
@Slf4j
public class DiyCoordinateAspect {

    /**
     * 处理请求前执行
     */
    @Before(value = "@annotation(customCoordinate)")
    public void boBefore(JoinPoint joinPoint, CustomCoordinate customCoordinate)
    {
        log.info("===========进入自定义坐标处理Before切面=================");
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            try {
                updateCoordinateFields(arg);
            } catch (IllegalAccessException | NoSuchFieldException e) {
                e.printStackTrace();
            }
        }
        log.info("==============自定义坐标处理Before切面结束===============");

    }

    /**
     *
     * <p>描述: 更新经纬度属性</p>
     * @author huangboran
     * @date 2024-04-25 10:41:00
     * @param obj
       type
     * @return void
     **/
    private void updateCoordinateFields(Object obj) throws IllegalAccessException, NoSuchFieldException {
        if (obj == null) {
            return;
        }
        // 反射获取对象类型
        Class<?> clazz = obj.getClass();

        //获取原属性
        Field epsgField = clazz.getDeclaredField("epsg");
        epsgField.setAccessible(true);  // 设置可以访问 private 属性

        // 获取 name 属性的值
        Integer epsg = (Integer) epsgField.get(obj);
        // 广州2000坐标系
        // 是否自定义坐标系
        if(CoordinateTransformUtil.DIY_COORDINATION.get(epsg)!=null){
            TransformParams params = CoordinateTransformUtil.DIY_COORDINATION.get(epsg);
            Field coordinateNField = clazz.getDeclaredField("coordinateN");
            coordinateNField.setAccessible(true);  // 设置可以访问 private 属性
                // 获取 name 属性的值
            Double coordinateN = (Double) coordinateNField.get(obj);

            Field coordinateEField = clazz.getDeclaredField("coordinateE");
            coordinateEField.setAccessible(true);  // 设置可以访问 private 属性
                // 获取 name 属性的值
            Double coordinateE = (Double) coordinateEField.get(obj);
            log.info("-------切面处理自定义坐标系 原坐标: coordinateE:{} ,coordinateN:{}",coordinateE,coordinateN);
            BigDecimal[] transform = params.fourParamsTransform(BigDecimal.valueOf(coordinateE), BigDecimal.valueOf(coordinateN));
            //设置转换后的经纬度
            log.info("-------切面处理自定义坐标系 经纬度: longitude:{} ,latitude:{}",transform[0].toPlainString(),transform[1].toPlainString());
            Field longitudeField = clazz.getDeclaredField("longitude");
            longitudeField.setAccessible(true);  // 设置可以访问 private 属性
            longitudeField.set(obj, transform[0].doubleValue());

            Field latitudeField = clazz.getDeclaredField("latitude");
            latitudeField.setAccessible(true);  // 设置可以访问 private 属性
            latitudeField.set(obj, transform[1].doubleValue());

        }

//        Field[] fields = clazz.getDeclaredFields();
//        // 更新创建和更新时间
//        for (Field field : fields) {
//            field.setAccessible(true);
//            String fieldName = field.getName();
//            if (field.getType().equals(Date.class) && ("createTime".equals(fieldName)||"updateTime".equals(fieldName)) ) {
//                field.set(obj, new Date());
//            }
//            if (field.getType().equals(LocalDateTime.class) && ("createTime".equals(fieldName)||"updateTime".equals(fieldName)) ) {
//                field.set(obj, LocalDateTime.now());
//            }
//        }

    }
}
