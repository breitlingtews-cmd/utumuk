package com.utum.map.domain.model.mobile;


import java.util.List;
import java.util.Objects;

/**
 * @创建时间 : 2023/9/22
 * @作者 : huangboran
 * @类描述 : 调查点地层岩性
 **/
public class FormationLithology {
    private List<FourthSeriesRecord> fourthSeriesRecords;
    private List<BedRock> bedRocksRecords;
    private List<JointFissure> jointFissures;

    public List<FourthSeriesRecord> getFourthSeriesRecords() {
        return fourthSeriesRecords;
    }

    public void setFourthSeriesRecords(List<FourthSeriesRecord> fourthSeriesRecords) {
        this.fourthSeriesRecords = fourthSeriesRecords;
    }

    public List<BedRock> getBedRocksRecords() {
        return bedRocksRecords;
    }

    public void setBedRocksRecords(List<BedRock> bedRocksRecords) {
        this.bedRocksRecords = bedRocksRecords;
    }

    public List<JointFissure> getJointFissures() {
        return jointFissures;
    }

    public void setJointFissures(List<JointFissure> jointFissures) {
        this.jointFissures = jointFissures;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FormationLithology)) return false;
        FormationLithology that = (FormationLithology) o;
        return Objects.equals(fourthSeriesRecords, that.fourthSeriesRecords) && Objects.equals(bedRocksRecords, that.bedRocksRecords) && Objects.equals(jointFissures, that.jointFissures);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fourthSeriesRecords, bedRocksRecords, jointFissures);
    }

    @Override
    public String toString() {
        return "FormationLithology{" +
                "fourthSeriesRecords=" + fourthSeriesRecords +
                ", bedRocksRecords=" + bedRocksRecords +
                ", jointFissures=" + jointFissures +
                '}';
    }
}
