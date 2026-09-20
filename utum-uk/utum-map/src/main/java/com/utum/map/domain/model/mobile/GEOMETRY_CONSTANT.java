package com.utum.map.domain.model.mobile;

/**
 * @创建时间 : 2023/7/10
 * @作者 : huangboran
 * @类描述 : 地理常量
 **/
public interface GEOMETRY_CONSTANT {
    String GEOJSON_CRS_EPSG_4326           = "EPSG:4326";
    String GEOJSON_CRS_WGS84               = "urn:ogc:def:crs:OGC:1.3:CRS84";
    String GEOJSON_CRS_WEB_MERCATOR        = "EPSG:3857";
    String GEOJSON_CRS_EPSG_3857           = "urn:ogc:def:crs:EPSG::3857";
    String GEOJSON_TYPE                    = "type";
    String GEOJSON_ID                      = "id";
    String GEOJSON_FEATURE_ID              = "FEATURE_ID";
    String GEOJSON_CRS                     = "crs";
    String GEOJSON_NAME                    = "name";
    String GEOJSON_PROPERTIES              = "properties";
    String GEOJSON_ATTACHES                = "attaches";
    String GEOJSON_BBOX                    = "bbox";
    String GEOJSON_TYPE_FEATURES           = "features";
    String GEOJSON_GEOMETRY                = "geometry";
    String GEOJSON_GEOMETRIES              = "geometries";
    String GEOJSON_COORDINATES             = "coordinates";
    String GEOJSON_TYPE_Point              = "Point";
    String GEOJSON_TYPE_MultiPoint         = "MultiPoint";
    String GEOJSON_TYPE_LineString         = "LineString";
    String GEOJSON_TYPE_MultiLineString    = "MultiLineString";
    String GEOJSON_TYPE_Polygon            = "Polygon";
    String GEOJSON_TYPE_MultiPolygon       = "MultiPolygon";
    String GEOJSON_TYPE_GeometryCollection = "GeometryCollection";
    String GEOJSON_TYPE_Feature            = "Feature";
    String GEOJSON_TYPE_FeatureCollection  = "FeatureCollection";

    String GEOJSON_FILE_TYPE = "GEOJSON";
    String SHP_FILE_TYPE = "SHP";
    String DXF_FILE_TYPE = "DXF";
    String KML_FILE_TYPE = "KML";
    String DWG_FILE_TYPE = "DWG";

    /**
     * field type
     */
    int FTInteger     = 0;
    int FTIntegerList = 1;
    int FTReal        = 2;
    int FTRealList    = 3;
    int FTString      = 4;
    int FTStringList  = 5;
    int FTBinary      = 8;
    int FTDateTime    = 10;
    int FTDate        = 11;
    int FTTime        = 12;

    /**
     * CRS
     */
    int CRS_WGS84        = 4326;
    int CRS_WEB_MERCATOR = 3857;

    String  CRS_WEB_MERCATOR_STRING = "EPSG:WGS 84 / Pseudo-Mercator";
    String  JTS_POINT  = "org.locationtech.jts.geom.Point";
    String  JTS_LINESTRING  = "org.locationtech.jts.geom.LineString";
    String  JTS_POLYGON  = "org.locationtech.jts.geom.Polygon";
    String  JTS_MULTIPOINT  = "org.locationtech.jts.geom.MultiPoint";
    String  JTS_MULTILINESTRING  = "org.locationtech.jts.geom.MultiLineString";
    String  JTS_MULTIPOLYGON  = "org.locationtech.jts.geom.MultiPolygon";
}
