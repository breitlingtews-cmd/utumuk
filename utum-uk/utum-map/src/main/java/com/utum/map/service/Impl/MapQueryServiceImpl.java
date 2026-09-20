package com.utum.map.service.Impl;


import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.domain.Result;
import com.utum.common.core.domain.ResultCode;
import com.utum.common.exception.ServiceException;
import com.utum.map.domain.vo.*;
import com.utum.map.service.IMapQueryService;
import lombok.SneakyThrows;
import org.geotools.geojson.feature.FeatureJSON;
import org.geotools.geometry.jts.JTS;
import org.geotools.kml.KMLConfiguration;
import org.geotools.referencing.CRS;
import org.geotools.xsd.PullParser;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.linearref.LengthLocationMap;
import org.locationtech.jts.linearref.LinearLocation;
import org.locationtech.jts.linearref.LocationIndexedLine;
import org.opengis.feature.simple.SimpleFeature;
import org.opengis.feature.simple.SimpleFeatureType;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import org.opengis.referencing.operation.TransformException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.*;

/**
 * @program: cloud_smart_u
 * @description:
 * @author: PXP
 * @create: 2022-07-14 18:30
 */
@Service
public class MapQueryServiceImpl implements IMapQueryService {

    @Autowired
    private ZkDesignMapper zkDesignMapper;


    /**
     * 方法描述: 点状缓冲区（圆形缓冲区）
     * 方法参数: [circleVo]
     * 返回值: com.youtuyoumu.postGisServer.config.result.Result
     * 作者: PXP
     * 创建时间: 2022/9/5
     */
    @Override
    public AjaxResult queryBoreByCircle(CircleVo circleVo) {


        try {
            if (circleVo.getProjectId()==null){
                circleVo.setProjectId(null);
            }
            Map<String ,Object> map = new HashMap<>();
            map.put("belongProjectId",circleVo.getProjectId());
            map.put("paramForPostGis",circleVo.getParamForPostGis());
            map.put("radius",circleVo.getRadius());
            List<ZkDesign> zkDesigns = zkDesignMapper.selectBoreholeWithGeometry(map);
            return AjaxResult.success().put("pointList", zkDesigns);
        } catch (Exception e) {

            e.printStackTrace();
            throw new ServiceException("查询钻孔失败");
        }


    }

    /**
     * 方法描述: 多边形查询
     * 方法参数: [polygonVo]
     * 返回值: com.youtuyoumu.postGisServer.config.result.Result
     * 作者: PXP
     * 创建时间: 2022/9/5
     */
    @Override
    public AjaxResult queryBoreByPolygon(PolygonVo polygonVo) {
        if (polygonVo.getProjectId()==null) polygonVo.setProjectId(null);

        try {

            Map<String ,Object> map = new HashMap<>();
            map.put("belongProjectId",polygonVo.getProjectId());
            map.put("polygonParam",polygonVo.getPolygonParam());
            List<ZkDesign> zkDesigns = zkDesignMapper.selectDrillHolesWithinPolygon(map);

            return AjaxResult.success().put("pointList", zkDesigns);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException("查询钻孔失败");
        }

    }


    /**
     * 方法描述: 绘制缓冲区及查询结果
     * 方法参数: [lineBufferVo]
     * 返回值: com.youtuyoumu.postGisServer.config.result.Result
     * 作者: PXP
     * 创建时间: 2022/9/6
     */
    @Override
    public AjaxResult drawLineBuffer(LineBufferVo lineBufferVo) {
        try{
            if (lineBufferVo.getProjectId()==null) lineBufferVo.setProjectId(null);
            ArrayList<Coordinate> datas = new ArrayList<>();
            for (int i = 0; i < lineBufferVo.getLineString().size() / 2; i++) {
                Coordinate coordinate = new Coordinate(Double.valueOf(lineBufferVo.getLineString().get(i * 2 + 1)), Double.valueOf(lineBufferVo.getLineString().get(i * 2)));
                datas.add(coordinate);
            }
            Coordinate[] coordinates = datas.toArray(new Coordinate[datas.size()]);
            LineString lineString = new GeometryFactory().createLineString(coordinates);
            lineString.setSRID(3857);
            Geometry buffer = lineString.buffer(lineBufferVo.getLineRange());
            Coordinate[] result = buffer.getCoordinates();
            return AjaxResult.success().put("lineBuffer", result);
        } catch (Exception e){
            e.printStackTrace();
            throw new ServiceException("查询绘制缓冲区失败");
        }

    }


    /**
     * 方法描述:  分析桩号点位
     * 方法参数: [mileageVo]
     * 返回值: com.youtuyoumu.postGisServer.config.result.Result
     * 作者: PXP
     * 创建时间: 2022/9/7
     */
    @Override
    public AjaxResult generateMileage(MileageVo mileageVo) {
        try{
        LineString lineString = openlayerToLineString(mileageVo.getLineString());
        Coordinate startCoordinate = lineString.getStartPoint().getCoordinate();
        Coordinate endCoordinate = lineString.getEndPoint().getCoordinate();
        List<Coordinate> mileagePoints = new ArrayList<Coordinate>();
        mileagePoints.add(startCoordinate);
        while (lineString.getLength() > mileageVo.getMileage()) {

            // 获取end点坐标
            Coordinate mileageCoordinate = lengthOnLineString2(lineString, mileageVo.getMileage());
            LocationIndexedLine lil = new LocationIndexedLine(lineString);
            LinearLocation start = lil.indexOf(mileageCoordinate);
            LinearLocation end = lil.indexOf(endCoordinate);
            mileagePoints.add(mileageCoordinate);
            lineString = (LineString) lil.extractLine(start, end);

        }
        mileagePoints.add(endCoordinate);
        return AjaxResult.success().put("mileagePoints", mileagePoints);
        } catch (Exception e){
            e.printStackTrace();
            throw new ServiceException("查询绘制桩号点位失败");
        }
    }

    /**
     * 方法描述:  读取kml文件返回geojson
     * 方法参数: [kmlVo]
     * 返回值: com.youtuyoumu.postGisServer.config.result.Result
     * 作者: PXP
     * 创建时间: 2022/9/8
     */
    @Override
    public AjaxResult readKml(KmlVo kmlVo) {
        MultipartFile file = kmlVo.getFile();
        FileInputStream fileInputStream = null;
        try {
            fileInputStream = (FileInputStream) file.getInputStream();
            String str = kmlToGeoJson(fileInputStream).toString();
            List<List<Double[]>> result = new ArrayList<>();

            //读取kml要素集数组
            JSONArray features = JSONObject.parseObject(str).getJSONArray("features");
            for (Object feature : features) {
                JSONObject f = (JSONObject) feature;
                String geoType;
                // 确认要素类型
                try {
                    geoType = f.getJSONObject("geometry").getString("type");
                }catch (Exception e){
                    e.printStackTrace();
                    continue;
                }
                if (geoType.equals("LineString")) {
                    List<Double[]> lineString = new ArrayList<Double[]>();
                    JSONArray coordinates = f.getJSONObject("geometry").getJSONArray("coordinates");
                    //循环要素坐标
                    for (Object coordinate : coordinates) {
                        JSONArray c = (JSONArray) coordinate;
                        //坐标转换
                        Coordinate sC = new Coordinate(Double.valueOf(String.valueOf( c.get(1))) ,Double.valueOf(String.valueOf( c.get(0))));
                        try {
                            Coordinate tC = transformCoordinate("EPSG:4326", "EPSG:3857", sC);
                            Double[] dc = new Double[]{tC.getX(),tC.getY()};
                            lineString.add(dc);
                        } catch (FactoryException e) {
                            e.printStackTrace();
                        } catch (TransformException e) {

                            e.printStackTrace();
                        }
                    }

                    result.add(lineString);
                }

            }
            return AjaxResult.success().put("coordinates", result);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException("读取kml失败");
        }
    }


    /**
     * 方法描述: todo 解析linestring
     * 方法参数: [data]
     * 返回值: org.locationtech.jts.geom.LineString
     * 作者: PXP
     * 创建时间: 2022/9/7
     */
    public LineString openlayerToLineString(ArrayList<String> data) {

        ArrayList<Coordinate> datas = new ArrayList<>();
        for (int i = 0; i < data.size() / 2; i++) {
            Coordinate coordinate = new Coordinate(Double.valueOf(data.get(i * 2)), Double.valueOf(data.get(i * 2 + 1)));
            datas.add(coordinate);
        }
        Coordinate[] coordinates = datas.toArray(new Coordinate[datas.size()]);
        LineString lineString = new GeometryFactory().createLineString(coordinates);
        lineString.setSRID(3857);

        return lineString;
    }


    public Coordinate lengthOnLineString2(Geometry roadLine, double length) {
        LocationIndexedLine locationIndexedLine = new LocationIndexedLine(roadLine);
        LinearLocation linearLocation = LengthLocationMap.getLocation(roadLine, length);
        Coordinate result = locationIndexedLine.extractPoint(linearLocation);
        return result;
    }


    /**
     * 方法描述: todo kml读取解析
     * 方法参数: [input]
     * 返回值: java.io.StringWriter
     * 作者: PXP
     * 创建时间: 2022/9/8
     */
    @SneakyThrows
    public static StringWriter kmlToGeoJson(InputStream input) {
        try {
            PullParser parser = new PullParser(new KMLConfiguration(), input, SimpleFeature.class);
            FeatureJSON fjson = new FeatureJSON();
            StringWriter sw = new StringWriter();
            SimpleFeature simpleFeature = (SimpleFeature) parser.parse();
            sw.append("{    \"type\": \"FeatureCollection\",    \"features\": [");
            while (simpleFeature != null) {
                SimpleFeatureType featureType = simpleFeature.getFeatureType();
                fjson.setFeatureType(featureType);
                fjson.writeFeature(simpleFeature, sw);
                simpleFeature = (SimpleFeature) parser.parse();
                if (simpleFeature != null) {
                    sw.append(",");
                }
            }
            sw.append("]}");
            sw.close();
            return sw;
        } catch (Exception e) {
//            log.error("KML 文件解析报错：{}", e.getMessage());
            return null;
        } finally {
            Objects.requireNonNull(input, "KML 文件输入流为空").close();
        }
    }


    /**
     * 方法描述:  坐标转换功能
     * 方法参数: [source, target, coordinate]
     * 返回值: org.locationtech.jts.geom.Coordinate
     * 作者: PXP
     * 创建时间: 2022/9/8
     */
    private Coordinate transformCoordinate(String source, String target, Coordinate coordinate) throws FactoryException, TransformException {

        Coordinate tar = new Coordinate();
        // WGS84 近经纬度
        CoordinateReferenceSystem sourceSys = CRS.decode(source);
        // WGS84 墨卡托投影
        CoordinateReferenceSystem targetSys = CRS.decode(target);
        MathTransform transform = CRS.findMathTransform(sourceSys, targetSys, true);
        JTS.transform(coordinate, tar, transform);
        return tar;
    }

}