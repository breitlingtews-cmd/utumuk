package com.utum.map.domain.model.mobile;

import java.util.Objects;

/**
 * @创建时间 : 2023/9/21
 * @作者 : huangboran
 * @类描述 : 第四系记录
 **/
public class FourthSeriesRecord {
    private String era;
    private String genesisType;
    private String soilName;
    private String color;
    private String layerThickness;
    private String materialComposition;
    private String plasticityState;
    private String density;

    public String getEra() {
        return era;
    }

    public void setEra(String era) {
        this.era = era;
    }

    public String getGenesisType() {
        return genesisType;
    }

    public void setGenesisType(String genesisType) {
        this.genesisType = genesisType;
    }

    public String getSoilName() {
        return soilName;
    }

    public void setSoilName(String soilName) {
        this.soilName = soilName;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getLayerThickness() {
        return layerThickness;
    }

    public void setLayerThickness(String layerThickness) {
        this.layerThickness = layerThickness;
    }

    public String getMaterialComposition() {
        return materialComposition;
    }

    public void setMaterialComposition(String materialComposition) {
        this.materialComposition = materialComposition;
    }

    public String getPlasticityState() {
        return plasticityState;
    }

    public void setPlasticityState(String plasticityState) {
        this.plasticityState = plasticityState;
    }

    public String getDensity() {
        return density;
    }

    public void setDensity(String density) {
        this.density = density;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FourthSeriesRecord)) return false;
        FourthSeriesRecord that = (FourthSeriesRecord) o;
        return Objects.equals(era, that.era) && Objects.equals(genesisType, that.genesisType) && Objects.equals(soilName, that.soilName) && Objects.equals(color, that.color) && Objects.equals(layerThickness, that.layerThickness) && Objects.equals(materialComposition, that.materialComposition) && Objects.equals(plasticityState, that.plasticityState) && Objects.equals(density, that.density);
    }

    @Override
    public int hashCode() {
        return Objects.hash(era, genesisType, soilName, color, layerThickness, materialComposition, plasticityState, density);
    }

    @Override
    public String toString() {
        return "FourthSeriesRecord{" +
                "era='" + era + '\'' +
                ", genesisType='" + genesisType + '\'' +
                ", soilName='" + soilName + '\'' +
                ", color='" + color + '\'' +
                ", layerThickness='" + layerThickness + '\'' +
                ", materialComposition='" + materialComposition + '\'' +
                ", plasticityState='" + plasticityState + '\'' +
                ", density='" + density + '\'' +
                '}';
    }
}
