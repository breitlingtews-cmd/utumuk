package com.utum.soiltest.domain.vo;

/**
 * 成果表表头信息（委托单位、工程名称、试验编号）
 */
public class ReportHeaderInfo {

    /** 工程名称 */
    private String projectName;

    /** 土工试验单位 */
    private String soilTestCompany;

    /** 业主单位（成果表委托单位默认值） */
    private String ownerCompany;

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getSoilTestCompany() {
        return soilTestCompany;
    }

    public void setSoilTestCompany(String soilTestCompany) {
        this.soilTestCompany = soilTestCompany;
    }

    public String getOwnerCompany() {
        return ownerCompany;
    }

    public void setOwnerCompany(String ownerCompany) {
        this.ownerCompany = ownerCompany;
    }
}
