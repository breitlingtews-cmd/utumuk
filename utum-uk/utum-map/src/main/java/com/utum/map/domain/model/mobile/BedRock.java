package com.utum.map.domain.model.mobile;

import java.util.Objects;

/**
 * @创建时间 : 2023/9/21
 * @作者 : huangboran
 * @类描述 : 基岩
 **/

public class BedRock {
        private String era; // 时代
        private String lithology; // 岩性
        private String geologicalStructure; // 产状
        private String rockColor; // 岩石颜色
        private String bedThickness; // 岩层厚度
        private String specialInterbedding; // 特殊夹层
        private String beddingContactRelationship; // 岩层接触关系
        private String beddingType; // 层理类型
        private String weatheringDegree; // 风化程度
        private String jointAndFractureDevelopmentDegree; // 节理裂隙发育程度

    public String getEra() {
        return era;
    }

    public void setEra(String era) {
        this.era = era;
    }

    public String getLithology() {
        return lithology;
    }

    public void setLithology(String lithology) {
        this.lithology = lithology;
    }

    public String getGeologicalStructure() {
        return geologicalStructure;
    }

    public void setGeologicalStructure(String geologicalStructure) {
        this.geologicalStructure = geologicalStructure;
    }

    public String getRockColor() {
        return rockColor;
    }

    public void setRockColor(String rockColor) {
        this.rockColor = rockColor;
    }

    public String getBedThickness() {
        return bedThickness;
    }

    public void setBedThickness(String bedThickness) {
        this.bedThickness = bedThickness;
    }

    public String getSpecialInterbedding() {
        return specialInterbedding;
    }

    public void setSpecialInterbedding(String specialInterbedding) {
        this.specialInterbedding = specialInterbedding;
    }

    public String getBeddingContactRelationship() {
        return beddingContactRelationship;
    }

    public void setBeddingContactRelationship(String beddingContactRelationship) {
        this.beddingContactRelationship = beddingContactRelationship;
    }

    public String getBeddingType() {
        return beddingType;
    }

    public void setBeddingType(String beddingType) {
        this.beddingType = beddingType;
    }

    public String getWeatheringDegree() {
        return weatheringDegree;
    }

    public void setWeatheringDegree(String weatheringDegree) {
        this.weatheringDegree = weatheringDegree;
    }

    public String getJointAndFractureDevelopmentDegree() {
        return jointAndFractureDevelopmentDegree;
    }

    public void setJointAndFractureDevelopmentDegree(String jointAndFractureDevelopmentDegree) {
        this.jointAndFractureDevelopmentDegree = jointAndFractureDevelopmentDegree;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BedRock)) return false;
        BedRock bedRock = (BedRock) o;
        return Objects.equals(era, bedRock.era) && Objects.equals(lithology, bedRock.lithology) && Objects.equals(geologicalStructure, bedRock.geologicalStructure) && Objects.equals(rockColor, bedRock.rockColor) && Objects.equals(bedThickness, bedRock.bedThickness) && Objects.equals(specialInterbedding, bedRock.specialInterbedding) && Objects.equals(beddingContactRelationship, bedRock.beddingContactRelationship) && Objects.equals(beddingType, bedRock.beddingType) && Objects.equals(weatheringDegree, bedRock.weatheringDegree) && Objects.equals(jointAndFractureDevelopmentDegree, bedRock.jointAndFractureDevelopmentDegree);
    }

    @Override
    public int hashCode() {
        return Objects.hash(era, lithology, geologicalStructure, rockColor, bedThickness, specialInterbedding, beddingContactRelationship, beddingType, weatheringDegree, jointAndFractureDevelopmentDegree);
    }

    @Override
    public String toString() {
        return "BedRock{" +
                "era='" + era + '\'' +
                ", lithology='" + lithology + '\'' +
                ", geologicalStructure='" + geologicalStructure + '\'' +
                ", rockColor='" + rockColor + '\'' +
                ", bedThickness='" + bedThickness + '\'' +
                ", specialInterbedding='" + specialInterbedding + '\'' +
                ", beddingContactRelationship='" + beddingContactRelationship + '\'' +
                ", beddingType='" + beddingType + '\'' +
                ", weatheringDegree='" + weatheringDegree + '\'' +
                ", jointAndFractureDevelopmentDegree='" + jointAndFractureDevelopmentDegree + '\'' +
                '}';
    }
}







