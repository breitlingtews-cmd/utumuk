package com.utum.map.domain.model.mobile;

import java.util.Objects;

/**
 * @创建时间 : 2023/9/22
 * @作者 : huangboran
 * @类描述 : 调查点基础信息
 **/
public class BaseInfo {
    private String weather;
    private String longitude;
    private String latitude;
    private String locationLeft;
    private String locationRight;
    private String surveyPointNumber;
    private String surveyPointMileage;
    private String structType;
    private String structName;
    private String structCenterStationNumber;
    private String structLength;
    private String structOther;
    private String landformType;
    private String landformShape;
    private String landformNote;

    public String getWeather() {
        return weather;
    }

    public void setWeather(String weather) {
        this.weather = weather;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLocationLeft() {
        return locationLeft;
    }

    public void setLocationLeft(String locationLeft) {
        this.locationLeft = locationLeft;
    }

    public String getLocationRight() {
        return locationRight;
    }

    public void setLocationRight(String locationRight) {
        this.locationRight = locationRight;
    }

    public String getSurveyPointNumber() {
        return surveyPointNumber;
    }

    public void setSurveyPointNumber(String surveyPointNumber) {
        this.surveyPointNumber = surveyPointNumber;
    }

    public String getSurveyPointMileage() {
        return surveyPointMileage;
    }

    public void setSurveyPointMileage(String surveyPointMileage) {
        this.surveyPointMileage = surveyPointMileage;
    }

    public String getStructType() {
        return structType;
    }

    public void setStructType(String structType) {
        this.structType = structType;
    }

    public String getStructName() {
        return structName;
    }

    public void setStructName(String structName) {
        this.structName = structName;
    }

    public String getStructCenterStationNumber() {
        return structCenterStationNumber;
    }

    public void setStructCenterStationNumber(String structCenterStationNumber) {
        this.structCenterStationNumber = structCenterStationNumber;
    }

    public String getStructLength() {
        return structLength;
    }

    public void setStructLength(String structLength) {
        this.structLength = structLength;
    }

    public String getStructOther() {
        return structOther;
    }

    public void setStructOther(String structOther) {
        this.structOther = structOther;
    }

    public String getLandformType() {
        return landformType;
    }

    public void setLandformType(String landformType) {
        this.landformType = landformType;
    }

    public String getLandformShape() {
        return landformShape;
    }

    public void setLandformShape(String landformShape) {
        this.landformShape = landformShape;
    }

    public String getLandformNote() {
        return landformNote;
    }

    public void setLandformNote(String landformNote) {
        this.landformNote = landformNote;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseInfo)) return false;
        BaseInfo baseInfo = (BaseInfo) o;
        return Objects.equals(weather, baseInfo.weather) && Objects.equals(longitude, baseInfo.longitude) && Objects.equals(latitude, baseInfo.latitude) && Objects.equals(locationLeft, baseInfo.locationLeft) && Objects.equals(locationRight, baseInfo.locationRight) && Objects.equals(surveyPointNumber, baseInfo.surveyPointNumber) && Objects.equals(surveyPointMileage, baseInfo.surveyPointMileage) && Objects.equals(structType, baseInfo.structType) && Objects.equals(structName, baseInfo.structName) && Objects.equals(structCenterStationNumber, baseInfo.structCenterStationNumber) && Objects.equals(structLength, baseInfo.structLength) && Objects.equals(structOther, baseInfo.structOther) && Objects.equals(landformType, baseInfo.landformType) && Objects.equals(landformShape, baseInfo.landformShape) && Objects.equals(landformNote, baseInfo.landformNote);
    }

    @Override
    public int hashCode() {
        return Objects.hash(weather, longitude, latitude, locationLeft, locationRight, surveyPointNumber, surveyPointMileage, structType, structName, structCenterStationNumber, structLength, structOther, landformType, landformShape, landformNote);
    }

    @Override
    public String toString() {
        return "BaseInfo{" +
                "weather='" + weather + '\'' +
                ", longitude='" + longitude + '\'' +
                ", latitude='" + latitude + '\'' +
                ", locationLeft='" + locationLeft + '\'' +
                ", locationRight='" + locationRight + '\'' +
                ", surveyPointNumber='" + surveyPointNumber + '\'' +
                ", surveyPointMileage='" + surveyPointMileage + '\'' +
                ", structType='" + structType + '\'' +
                ", structName='" + structName + '\'' +
                ", structCenterStationNumber='" + structCenterStationNumber + '\'' +
                ", structLength='" + structLength + '\'' +
                ", structOther='" + structOther + '\'' +
                ", landformType='" + landformType + '\'' +
                ", landformShape='" + landformShape + '\'' +
                ", landformNote='" + landformNote + '\'' +
                '}';
    }
}
