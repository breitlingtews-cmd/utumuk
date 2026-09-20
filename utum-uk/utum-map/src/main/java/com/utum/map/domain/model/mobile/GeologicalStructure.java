package com.utum.map.domain.model.mobile;

import java.util.Objects;

/**
 * @创建时间 : 2023/9/22
 * @作者 : huangboran
 * @类描述 : 调查点地质构造
 **/
public class GeologicalStructure {
    private String foldsType;
    private String foldsRockSequence;
    private String foldsOccurrenceLeft;
    private String foldsOccurrenceRight;
    private String foldsBelongingStructuralSystem;
    private String foldsSymmetry;
    private String fractureType;
    private String fractureRockSequence;
    private String fractureOccurrenceUp;
    private String fractureOccurrenceDown;
    private String fractureOccurrenceFaultPlane;
    private String fractureFillingMaterial;
    private String fractureWidth;
    private String fractureDegreeOfCementation;

    public String getFoldsType() {
        return foldsType;
    }

    public void setFoldsType(String foldsType) {
        this.foldsType = foldsType;
    }

    public String getFoldsRockSequence() {
        return foldsRockSequence;
    }

    public void setFoldsRockSequence(String foldsRockSequence) {
        this.foldsRockSequence = foldsRockSequence;
    }

    public String getFoldsOccurrenceLeft() {
        return foldsOccurrenceLeft;
    }

    public void setFoldsOccurrenceLeft(String foldsOccurrenceLeft) {
        this.foldsOccurrenceLeft = foldsOccurrenceLeft;
    }

    public String getFoldsOccurrenceRight() {
        return foldsOccurrenceRight;
    }

    public void setFoldsOccurrenceRight(String foldsOccurrenceRight) {
        this.foldsOccurrenceRight = foldsOccurrenceRight;
    }

    public String getFoldsBelongingStructuralSystem() {
        return foldsBelongingStructuralSystem;
    }

    public void setFoldsBelongingStructuralSystem(String foldsBelongingStructuralSystem) {
        this.foldsBelongingStructuralSystem = foldsBelongingStructuralSystem;
    }

    public String getFoldsSymmetry() {
        return foldsSymmetry;
    }

    public void setFoldsSymmetry(String foldsSymmetry) {
        this.foldsSymmetry = foldsSymmetry;
    }

    public String getFractureType() {
        return fractureType;
    }

    public void setFractureType(String fractureType) {
        this.fractureType = fractureType;
    }

    public String getFractureRockSequence() {
        return fractureRockSequence;
    }

    public void setFractureRockSequence(String fractureRockSequence) {
        this.fractureRockSequence = fractureRockSequence;
    }

    public String getFractureOccurrenceUp() {
        return fractureOccurrenceUp;
    }

    public void setFractureOccurrenceUp(String fractureOccurrenceUp) {
        this.fractureOccurrenceUp = fractureOccurrenceUp;
    }

    public String getFractureOccurrenceDown() {
        return fractureOccurrenceDown;
    }

    public void setFractureOccurrenceDown(String fractureOccurrenceDown) {
        this.fractureOccurrenceDown = fractureOccurrenceDown;
    }

    public String getFractureOccurrenceFaultPlane() {
        return fractureOccurrenceFaultPlane;
    }

    public void setFractureOccurrenceFaultPlane(String fractureOccurrenceFaultPlane) {
        this.fractureOccurrenceFaultPlane = fractureOccurrenceFaultPlane;
    }

    public String getFractureFillingMaterial() {
        return fractureFillingMaterial;
    }

    public void setFractureFillingMaterial(String fractureFillingMaterial) {
        this.fractureFillingMaterial = fractureFillingMaterial;
    }

    public String getFractureWidth() {
        return fractureWidth;
    }

    public void setFractureWidth(String fractureWidth) {
        this.fractureWidth = fractureWidth;
    }

    public String getFractureDegreeOfCementation() {
        return fractureDegreeOfCementation;
    }

    public void setFractureDegreeOfCementation(String fractureDegreeOfCementation) {
        this.fractureDegreeOfCementation = fractureDegreeOfCementation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GeologicalStructure)) return false;
        GeologicalStructure that = (GeologicalStructure) o;
        return Objects.equals(foldsType, that.foldsType) && Objects.equals(foldsRockSequence, that.foldsRockSequence) && Objects.equals(foldsOccurrenceLeft, that.foldsOccurrenceLeft) && Objects.equals(foldsOccurrenceRight, that.foldsOccurrenceRight) && Objects.equals(foldsBelongingStructuralSystem, that.foldsBelongingStructuralSystem) && Objects.equals(foldsSymmetry, that.foldsSymmetry) && Objects.equals(fractureType, that.fractureType) && Objects.equals(fractureRockSequence, that.fractureRockSequence) && Objects.equals(fractureOccurrenceUp, that.fractureOccurrenceUp) && Objects.equals(fractureOccurrenceDown, that.fractureOccurrenceDown) && Objects.equals(fractureOccurrenceFaultPlane, that.fractureOccurrenceFaultPlane) && Objects.equals(fractureFillingMaterial, that.fractureFillingMaterial) && Objects.equals(fractureWidth, that.fractureWidth) && Objects.equals(fractureDegreeOfCementation, that.fractureDegreeOfCementation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(foldsType, foldsRockSequence, foldsOccurrenceLeft, foldsOccurrenceRight, foldsBelongingStructuralSystem, foldsSymmetry, fractureType, fractureRockSequence, fractureOccurrenceUp, fractureOccurrenceDown, fractureOccurrenceFaultPlane, fractureFillingMaterial, fractureWidth, fractureDegreeOfCementation);
    }

    @Override
    public String toString() {
        return "GeologicalStructure{" +
                "foldsType='" + foldsType + '\'' +
                ", foldsRockSequence='" + foldsRockSequence + '\'' +
                ", foldsOccurrenceLeft='" + foldsOccurrenceLeft + '\'' +
                ", foldsOccurrenceRight='" + foldsOccurrenceRight + '\'' +
                ", foldsBelongingStructuralSystem='" + foldsBelongingStructuralSystem + '\'' +
                ", foldsSymmetry='" + foldsSymmetry + '\'' +
                ", fractureType='" + fractureType + '\'' +
                ", fractureRockSequence='" + fractureRockSequence + '\'' +
                ", fractureOccurrenceUp='" + fractureOccurrenceUp + '\'' +
                ", fractureOccurrenceDown='" + fractureOccurrenceDown + '\'' +
                ", fractureOccurrenceFaultPlane='" + fractureOccurrenceFaultPlane + '\'' +
                ", fractureFillingMaterial='" + fractureFillingMaterial + '\'' +
                ", fractureWidth='" + fractureWidth + '\'' +
                ", fractureDegreeOfCementation='" + fractureDegreeOfCementation + '\'' +
                '}';
    }
}
