package com.utum.common.utils.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.proj4j.*;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * @author : huangboran
 * @date : 2025-01-07-11:43
 * @description : 坐标转换参数
 **/
@Data
@Slf4j
@AllArgsConstructor
public class TransformParams {
    // 4参数或7参数
    private Integer type;
    private Integer crsCode;
    //4参数 东平移
    private Double dx;
    //4参数 北平移
    private Double dy;
    //4参数 旋转角（弧度）
    private Double rotationAngle;
    //4参数 尺度
    private Double scale;


    /**
     * 四参数坐标转换方法
     *
     * @param x 原始坐标x
     * @param y 原始坐标y
     * @return 转换后的坐标数组 [x2, y2]
     */
    public  BigDecimal[] fourParamsTransform(BigDecimal x, BigDecimal y) {

        BigDecimal DX = BigDecimal.valueOf(dx);
        BigDecimal DY= BigDecimal.valueOf(dy) ;
        BigDecimal T = BigDecimal.valueOf(rotationAngle);
        BigDecimal K = BigDecimal.valueOf(scale);

        switch (this.crsCode){
            //广州2000到国家2000（4526）
            case 900914:
                MathContext mc = new MathContext(16, RoundingMode.HALF_UP);
                // 计算 cos(T) 和 sin(T)
                BigDecimal cosT = new BigDecimal(Math.cos(T.doubleValue()), mc);
                BigDecimal sinT = new BigDecimal(Math.sin(T.doubleValue()), mc);
                // 计算新的 x 和 y
                BigDecimal xPart = cosT.multiply(x, mc).subtract(sinT.multiply(y, mc), mc);
                BigDecimal yPart = sinT.multiply(x, mc).add(cosT.multiply(y, mc), mc);
                BigDecimal x2 = DX.add(K.multiply(xPart, mc), mc);
                BigDecimal y2 = DY.add(K.multiply(yPart, mc), mc);
                // 国家2000到经纬度
                CRSFactory crsFactory = new CRSFactory();
                CoordinateReferenceSystem WGS84 = crsFactory.createFromParameters("WGS84",
                        "+proj=longlat +datum=WGS84 +no_defs");
                CoordinateReferenceSystem CGCS2000 = crsFactory.createFromParameters("CGCS2000",
                        "+proj=tmerc +lat_0=0 +lon_0=114 +k=1 +x_0=38500000 +y_0=0 +ellps=GRS80 +units=m +no_defs");
                CoordinateTransformFactory ctFactory = new CoordinateTransformFactory();
                CoordinateTransform wgsToUtm = ctFactory.createTransform(CGCS2000,WGS84);
                ProjCoordinate result = new ProjCoordinate();
                wgsToUtm.transform(new ProjCoordinate(x2.doubleValue(), y2.doubleValue()), result);
                log.info("\n900914测试广州2000原坐标:{},{}\n900914测试转换国家2000原坐标:{},{}\n900914测试转换后经纬度坐标:{},{}",x.toPlainString(),y.toPlainString(),x2.toPlainString(),y2.toPlainString(),result.x,result.y);
                return new BigDecimal[]{BigDecimal.valueOf(result.x), BigDecimal.valueOf(result.y)};
            default:
                break;
        }

        return new BigDecimal[]{BigDecimal.valueOf(0d), BigDecimal.valueOf(0d)};

    }

}
