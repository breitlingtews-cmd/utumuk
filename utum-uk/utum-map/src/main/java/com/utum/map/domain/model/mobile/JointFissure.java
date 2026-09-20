package com.utum.map.domain.model.mobile;

import java.util.Objects;

/**
 * @创建时间 : 2023/9/21
 * @作者 : huangboran
 * @类描述 : 节理裂隙 记录
 **/
public class JointFissure {
    private String geologicalStructure;
    private String length;
    private String width;
    private String spacingBetweenJoints;
    private String density;
    private String fillMaterial;
    private String topography;
    private String roughnessOfJointSurfaces;
    private String crossCuttingRelationships;

    public String getGeologicalStructure() {
        return geologicalStructure;
    }

    public void setGeologicalStructure(String geologicalStructure) {
        this.geologicalStructure = geologicalStructure;
    }

    public String getLength() {
        return length;
    }

    public void setLength(String length) {
        this.length = length;
    }

    public String getWidth() {
        return width;
    }

    public void setWidth(String width) {
        this.width = width;
    }

    public String getSpacingBetweenJoints() {
        return spacingBetweenJoints;
    }

    public void setSpacingBetweenJoints(String spacingBetweenJoints) {
        this.spacingBetweenJoints = spacingBetweenJoints;
    }

    public String getDensity() {
        return density;
    }

    public void setDensity(String density) {
        this.density = density;
    }

    public String getFillMaterial() {
        return fillMaterial;
    }

    public void setFillMaterial(String fillMaterial) {
        this.fillMaterial = fillMaterial;
    }

    public String getTopography() {
        return topography;
    }

    public void setTopography(String topography) {
        this.topography = topography;
    }

    public String getRoughnessOfJointSurfaces() {
        return roughnessOfJointSurfaces;
    }

    public void setRoughnessOfJointSurfaces(String roughnessOfJointSurfaces) {
        this.roughnessOfJointSurfaces = roughnessOfJointSurfaces;
    }

    public String getCrossCuttingRelationships() {
        return crossCuttingRelationships;
    }

    public void setCrossCuttingRelationships(String crossCuttingRelationships) {
        this.crossCuttingRelationships = crossCuttingRelationships;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof JointFissure)) return false;
        JointFissure that = (JointFissure) o;
        return Objects.equals(geologicalStructure, that.geologicalStructure) && Objects.equals(length, that.length) && Objects.equals(width, that.width) && Objects.equals(spacingBetweenJoints, that.spacingBetweenJoints) && Objects.equals(density, that.density) && Objects.equals(fillMaterial, that.fillMaterial) && Objects.equals(topography, that.topography) && Objects.equals(roughnessOfJointSurfaces, that.roughnessOfJointSurfaces) && Objects.equals(crossCuttingRelationships, that.crossCuttingRelationships);
    }

    @Override
    public int hashCode() {
        return Objects.hash(geologicalStructure, length, width, spacingBetweenJoints, density, fillMaterial, topography, roughnessOfJointSurfaces, crossCuttingRelationships);
    }

    @Override
    public String toString() {
        return "JointFissure{" +
                "geologicalStructure='" + geologicalStructure + '\'' +
                ", length='" + length + '\'' +
                ", width='" + width + '\'' +
                ", spacingBetweenJoints='" + spacingBetweenJoints + '\'' +
                ", density='" + density + '\'' +
                ", fillMaterial='" + fillMaterial + '\'' +
                ", topography='" + topography + '\'' +
                ", roughnessOfJointSurfaces='" + roughnessOfJointSurfaces + '\'' +
                ", crossCuttingRelationships='" + crossCuttingRelationships + '\'' +
                '}';
    }
}
