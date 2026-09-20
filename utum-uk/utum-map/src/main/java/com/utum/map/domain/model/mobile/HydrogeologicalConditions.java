package com.utum.map.domain.model.mobile;

import java.util.Objects;

/**
 * @创建时间 : 2023/9/22
 * @作者 : huangboran
 * @类描述 : 调查点 水文地质条件
 **/
public class HydrogeologicalConditions {
    private String surfaceWaterType;
    private String surfaceWaterDepth;
    private String surfaceWaterFlow;
    private String surfaceWaterDegreeOfErosionOfRiverbanks;
    private String surfaceWaterNaturalOutcrop;
    private String groundwaterType;
    private String groundwaterWaterMeasuringWaterLevel;
    private String highOfLowWaterLevel;
    private String groundwaterSeasonalVariation;
    private String groundwaterNote;
    private String badGeologyType;
    private String badGeologyNote;
    private String specialSoilType;
    private String specialSoilNote;

    public String getSurfaceWaterType() {
        return surfaceWaterType;
    }

    public void setSurfaceWaterType(String surfaceWaterType) {
        this.surfaceWaterType = surfaceWaterType;
    }

    public String getSurfaceWaterDepth() {
        return surfaceWaterDepth;
    }

    public void setSurfaceWaterDepth(String surfaceWaterDepth) {
        this.surfaceWaterDepth = surfaceWaterDepth;
    }

    public String getSurfaceWaterFlow() {
        return surfaceWaterFlow;
    }

    public void setSurfaceWaterFlow(String surfaceWaterFlow) {
        this.surfaceWaterFlow = surfaceWaterFlow;
    }

    public String getSurfaceWaterDegreeOfErosionOfRiverbanks() {
        return surfaceWaterDegreeOfErosionOfRiverbanks;
    }

    public void setSurfaceWaterDegreeOfErosionOfRiverbanks(String surfaceWaterDegreeOfErosionOfRiverbanks) {
        this.surfaceWaterDegreeOfErosionOfRiverbanks = surfaceWaterDegreeOfErosionOfRiverbanks;
    }

    public String getSurfaceWaterNaturalOutcrop() {
        return surfaceWaterNaturalOutcrop;
    }

    public void setSurfaceWaterNaturalOutcrop(String surfaceWaterNaturalOutcrop) {
        this.surfaceWaterNaturalOutcrop = surfaceWaterNaturalOutcrop;
    }

    public String getGroundwaterType() {
        return groundwaterType;
    }

    public void setGroundwaterType(String groundwaterType) {
        this.groundwaterType = groundwaterType;
    }

    public String getGroundwaterWaterMeasuringWaterLevel() {
        return groundwaterWaterMeasuringWaterLevel;
    }

    public void setGroundwaterWaterMeasuringWaterLevel(String groundwaterWaterMeasuringWaterLevel) {
        this.groundwaterWaterMeasuringWaterLevel = groundwaterWaterMeasuringWaterLevel;
    }

    public String getHighOfLowWaterLevel() {
        return highOfLowWaterLevel;
    }

    public void setHighOfLowWaterLevel(String highOfLowWaterLevel) {
        this.highOfLowWaterLevel = highOfLowWaterLevel;
    }

    public String getGroundwaterSeasonalVariation() {
        return groundwaterSeasonalVariation;
    }

    public void setGroundwaterSeasonalVariation(String groundwaterSeasonalVariation) {
        this.groundwaterSeasonalVariation = groundwaterSeasonalVariation;
    }

    public String getGroundwaterNote() {
        return groundwaterNote;
    }

    public void setGroundwaterNote(String groundwaterNote) {
        this.groundwaterNote = groundwaterNote;
    }

    public String getBadGeologyType() {
        return badGeologyType;
    }

    public void setBadGeologyType(String badGeologyType) {
        this.badGeologyType = badGeologyType;
    }

    public String getBadGeologyNote() {
        return badGeologyNote;
    }

    public void setBadGeologyNote(String badGeologyNote) {
        this.badGeologyNote = badGeologyNote;
    }

    public String getSpecialSoilType() {
        return specialSoilType;
    }

    public void setSpecialSoilType(String specialSoilType) {
        this.specialSoilType = specialSoilType;
    }

    public String getSpecialSoilNote() {
        return specialSoilNote;
    }

    public void setSpecialSoilNote(String specialSoilNote) {
        this.specialSoilNote = specialSoilNote;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HydrogeologicalConditions)) return false;
        HydrogeologicalConditions that = (HydrogeologicalConditions) o;
        return Objects.equals(surfaceWaterType, that.surfaceWaterType) && Objects.equals(surfaceWaterDepth, that.surfaceWaterDepth) && Objects.equals(surfaceWaterFlow, that.surfaceWaterFlow) && Objects.equals(surfaceWaterDegreeOfErosionOfRiverbanks, that.surfaceWaterDegreeOfErosionOfRiverbanks) && Objects.equals(surfaceWaterNaturalOutcrop, that.surfaceWaterNaturalOutcrop) && Objects.equals(groundwaterType, that.groundwaterType) && Objects.equals(groundwaterWaterMeasuringWaterLevel, that.groundwaterWaterMeasuringWaterLevel) && Objects.equals(highOfLowWaterLevel, that.highOfLowWaterLevel) && Objects.equals(groundwaterSeasonalVariation, that.groundwaterSeasonalVariation) && Objects.equals(groundwaterNote, that.groundwaterNote) && Objects.equals(badGeologyType, that.badGeologyType) && Objects.equals(badGeologyNote, that.badGeologyNote) && Objects.equals(specialSoilType, that.specialSoilType) && Objects.equals(specialSoilNote, that.specialSoilNote);
    }

    @Override
    public int hashCode() {
        return Objects.hash(surfaceWaterType, surfaceWaterDepth, surfaceWaterFlow, surfaceWaterDegreeOfErosionOfRiverbanks, surfaceWaterNaturalOutcrop, groundwaterType, groundwaterWaterMeasuringWaterLevel, highOfLowWaterLevel, groundwaterSeasonalVariation, groundwaterNote, badGeologyType, badGeologyNote, specialSoilType, specialSoilNote);
    }

    @Override
    public String toString() {
        return "HydrogeologicalConditions{" +
                "surfaceWaterType='" + surfaceWaterType + '\'' +
                ", surfaceWaterDepth='" + surfaceWaterDepth + '\'' +
                ", surfaceWaterFlow='" + surfaceWaterFlow + '\'' +
                ", surfaceWaterDegreeOfErosionOfRiverbanks='" + surfaceWaterDegreeOfErosionOfRiverbanks + '\'' +
                ", surfaceWaterNaturalOutcrop='" + surfaceWaterNaturalOutcrop + '\'' +
                ", groundwaterType='" + groundwaterType + '\'' +
                ", groundwaterWaterMeasuringWaterLevel='" + groundwaterWaterMeasuringWaterLevel + '\'' +
                ", highOfLowWaterLevel='" + highOfLowWaterLevel + '\'' +
                ", groundwaterSeasonalVariation='" + groundwaterSeasonalVariation + '\'' +
                ", groundwaterNote='" + groundwaterNote + '\'' +
                ", badGeologyType='" + badGeologyType + '\'' +
                ", badGeologyNote='" + badGeologyNote + '\'' +
                ", specialSoilType='" + specialSoilType + '\'' +
                ", specialSoilNote='" + specialSoilNote + '\'' +
                '}';
    }
}
