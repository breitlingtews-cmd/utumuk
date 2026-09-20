-- =====================================================
-- 水腐蚀性试验过程数据表 (完整版)
-- 表名: geo_water_corrosion_process
-- 整合来源: 20251230、20260206(calculate_fields + hardness_fields)
-- 整合时间: 2026-02-12
-- =====================================================

DROP TABLE IF EXISTS geo_water_corrosion_process;
CREATE TABLE geo_water_corrosion_process (
    id                      VARCHAR(32)     PRIMARY KEY,
    project_id              VARCHAR(32),
    entrust_id              VARCHAR(32),
    batch_id                VARCHAR(32),
    sample_id               VARCHAR(32),
    sample_no               VARCHAR(100),
    ph_temperature          DECIMAL(10,4),
    ph_value                DECIMAL(10,4),
    -- HCO3酚酞
    hco3_phenol_init_a      DECIMAL(10,4),
    hco3_phenol_final_a     DECIMAL(10,4),
    hco3_phenol_init_b      DECIMAL(10,4),
    hco3_phenol_final_b     DECIMAL(10,4),
    hco3_phenol_blank_init  DECIMAL(10,4),
    hco3_phenol_blank_final DECIMAL(10,4),
    hco3_phenol_molar       DECIMAL(10,5),
    hco3_phenol_equiv       VARCHAR(32),
    hco3_phenol_equiv_calculate   DECIMAL(18,6),
    hco3_phenol_molar_calculate   DECIMAL(18,6),
    hco3_phenol_hardness_calculate DECIMAL(18,6),
    -- HCO3甲基橙
    hco3_methyl_init_a      DECIMAL(10,4),
    hco3_methyl_final_a     DECIMAL(10,4),
    hco3_methyl_init_b      DECIMAL(10,4),
    hco3_methyl_final_b     DECIMAL(10,4),
    hco3_methyl_blank_init  DECIMAL(10,4),
    hco3_methyl_blank_final DECIMAL(10,4),
    hco3_methyl_molar       DECIMAL(10,5),
    hco3_methyl_equiv       VARCHAR(32),
    hco3_methyl_equiv_calculate   DECIMAL(18,6),
    hco3_methyl_molar_calculate   DECIMAL(18,6),
    hco3_methyl_hardness_calculate DECIMAL(18,6),
    -- CO2游离
    co2_free_init_a         DECIMAL(10,4),
    co2_free_final_a        DECIMAL(10,4),
    co2_free_init_b         DECIMAL(10,4),
    co2_free_final_b        DECIMAL(10,4),
    co2_free_blank_init     DECIMAL(10,4),
    co2_free_blank_final    DECIMAL(10,4),
    co2_free_molar          DECIMAL(10,5),
    co2_free_equiv          VARCHAR(32),
    co2_free_equiv_calculate      DECIMAL(18,6),
    co2_free_molar_calculate      DECIMAL(18,6),
    co2_free_hardness_calculate   DECIMAL(18,6),
    -- Cl-氯离子
    cl_init_a               DECIMAL(10,4),
    cl_final_a              DECIMAL(10,4),
    cl_init_b               DECIMAL(10,4),
    cl_final_b              DECIMAL(10,4),
    cl_blank_init           DECIMAL(10,4),
    cl_blank_final          DECIMAL(10,4),
    cl_molar                DECIMAL(10,5),
    cl_equiv                VARCHAR(32),
    cl_equiv_calculate            DECIMAL(18,6),
    cl_molar_calculate            DECIMAL(18,6),
    cl_hardness_calculate         DECIMAL(18,6),
    -- 1/2总碱
    total_alkali_init_a     DECIMAL(10,4),
    total_alkali_final_a    DECIMAL(10,4),
    total_alkali_init_b     DECIMAL(10,4),
    total_alkali_final_b    DECIMAL(10,4),
    total_alkali_blank_init DECIMAL(10,4),
    total_alkali_blank_final DECIMAL(10,4),
    total_alkali_molar      DECIMAL(10,5),
    total_alkali_equiv      VARCHAR(32),
    total_alkali_equiv_calculate  DECIMAL(18,6),
    total_alkali_molar_calculate  DECIMAL(18,6),
    total_alkali_hardness_calculate DECIMAL(18,6),
    -- 1/2Ca2+ 钙离子
    ca_init_a               DECIMAL(10,4),
    ca_final_a              DECIMAL(10,4),
    ca_init_b               DECIMAL(10,4),
    ca_final_b              DECIMAL(10,4),
    ca_blank_init           DECIMAL(10,4),
    ca_blank_final          DECIMAL(10,4),
    ca_molar                DECIMAL(10,5),
    ca_equiv                VARCHAR(32),
    ca_equiv_calculate            DECIMAL(18,6),
    ca_molar_calculate            DECIMAL(18,6),
    ca_hardness_calculate         DECIMAL(18,6),
    -- 1/2Mg2+ 镁离子
    mg_init_a               DECIMAL(10,4),
    mg_final_a              DECIMAL(10,4),
    mg_init_b               DECIMAL(10,4),
    mg_final_b              DECIMAL(10,4),
    mg_blank_init           DECIMAL(10,4),
    mg_blank_final          DECIMAL(10,4),
    mg_molar                DECIMAL(10,5),
    mg_equiv                VARCHAR(32),
    mg_equiv_calculate            DECIMAL(18,6),
    mg_molar_calculate            DECIMAL(18,6),
    mg_hardness_calculate         DECIMAL(18,6),
    -- 1/2SO42- 硫酸根
    so4_init_a              DECIMAL(10,4),
    so4_final_a             DECIMAL(10,4),
    so4_init_b              DECIMAL(10,4),
    so4_final_b             DECIMAL(10,4),
    so4_blank_init          DECIMAL(10,4),
    so4_blank_final         DECIMAL(10,4),
    so4_molar               DECIMAL(10,5),
    so4_equiv               VARCHAR(32),
    so4_equiv_calculate           DECIMAL(18,6),
    so4_molar_calculate           DECIMAL(18,6),
    so4_hardness_calculate        DECIMAL(18,6),
    -- CO2侵蚀
    co2_corr_init_a         DECIMAL(10,4),
    co2_corr_final_a        DECIMAL(10,4),
    co2_corr_init_b         DECIMAL(10,4),
    co2_corr_final_b        DECIMAL(10,4),
    co2_corr_blank_init     DECIMAL(10,4),
    co2_corr_blank_final    DECIMAL(10,4),
    co2_corr_molar          DECIMAL(10,5),
    co2_corr_equiv          VARCHAR(32),
    co2_corr_equiv_calculate      DECIMAL(18,6),
    co2_corr_molar_calculate      DECIMAL(18,6),
    co2_corr_hardness_calculate   DECIMAL(18,6),
    -- OH- 氢氧根
    oh_init_a               DECIMAL(10,4),
    oh_final_a              DECIMAL(10,4),
    oh_init_b               DECIMAL(10,4),
    oh_final_b              DECIMAL(10,4),
    oh_blank_init           DECIMAL(10,4),
    oh_blank_final          DECIMAL(10,4),
    oh_molar                DECIMAL(10,5),
    oh_equiv                VARCHAR(32),
    oh_equiv_calculate            DECIMAL(18,6),
    oh_molar_calculate            DECIMAL(18,6),
    oh_hardness_calculate         DECIMAL(18,6),
    -- 1/2CO32- 碳酸根
    co3_init_a              DECIMAL(10,4),
    co3_final_a             DECIMAL(10,4),
    co3_init_b              DECIMAL(10,4),
    co3_final_b             DECIMAL(10,4),
    co3_blank_init          DECIMAL(10,4),
    co3_blank_final         DECIMAL(10,4),
    co3_molar               DECIMAL(10,5),
    co3_equiv               VARCHAR(32),
    co3_equiv_calculate           DECIMAL(18,6),
    co3_molar_calculate           DECIMAL(18,6),
    co3_hardness_calculate        DECIMAL(18,6),
    -- NH4+ 铵离子
    nh4_absorbance          DECIMAL(10,4),
    nh4_content             DECIMAL(10,4),
    nh4_molar               DECIMAL(10,5),
    nh4_equiv               VARCHAR(32),
    nh4_equiv_calculate           DECIMAL(18,6),
    nh4_molar_calculate           DECIMAL(18,6),
    nh4_hardness_calculate        DECIMAL(18,6),
    -- 腐蚀性评价结果
    corrosion_evaluation    VARCHAR(500),
    -- 试验人员信息
    tester_id               BIGINT,
    reviewer_id             BIGINT,
    test_date               DATE,
    remark                  VARCHAR(500),
    -- 系统字段
    create_by               VARCHAR(64),
    create_time             TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    update_by               VARCHAR(64),
    update_time             TIMESTAMP,
    del_flag                CHAR(1)         DEFAULT '0'
);

COMMENT ON TABLE geo_water_corrosion_process IS '水腐蚀性试验过程数据表';
COMMENT ON COLUMN geo_water_corrosion_process.id IS '主键ID(UUID)';
COMMENT ON COLUMN geo_water_corrosion_process.project_id IS '项目ID';
COMMENT ON COLUMN geo_water_corrosion_process.entrust_id IS '委托ID';
COMMENT ON COLUMN geo_water_corrosion_process.batch_id IS '批次ID';
COMMENT ON COLUMN geo_water_corrosion_process.sample_id IS '样品ID';
COMMENT ON COLUMN geo_water_corrosion_process.sample_no IS '样品编号';
COMMENT ON COLUMN geo_water_corrosion_process.ph_temperature IS 'PH温度(℃)';
COMMENT ON COLUMN geo_water_corrosion_process.ph_value IS 'PH值';
-- 各离子计算字段注释
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_equiv_calculate IS 'HCO3酚酞含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_molar_calculate IS 'HCO3酚酞摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_hardness_calculate IS 'HCO3酚酞硬度计算值ρ(CaCO3)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_equiv_calculate IS 'HCO3甲基橙含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_molar_calculate IS 'HCO3甲基橙摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_hardness_calculate IS 'HCO3甲基橙硬度计算值ρ(CaCO3)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_equiv_calculate IS 'CO2游离含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_molar_calculate IS 'CO2游离摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_hardness_calculate IS 'CO2游离硬度计算值ρ(CaCO3)';
COMMENT ON COLUMN geo_water_corrosion_process.cl_equiv_calculate IS 'Cl-含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.cl_molar_calculate IS 'Cl-摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.cl_hardness_calculate IS 'Cl-硬度计算值ρ(CaCO3)';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_equiv_calculate IS '1/2总碱含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_molar_calculate IS '1/2总碱摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_hardness_calculate IS '1/2总碱硬度计算值ρ(CaCO3)';
COMMENT ON COLUMN geo_water_corrosion_process.ca_equiv_calculate IS '1/2Ca2+含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.ca_molar_calculate IS '1/2Ca2+摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.ca_hardness_calculate IS '1/2Ca2+硬度计算值ρ(CaCO3)';
COMMENT ON COLUMN geo_water_corrosion_process.mg_equiv_calculate IS '1/2Mg2+含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.mg_molar_calculate IS '1/2Mg2+摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.mg_hardness_calculate IS '1/2Mg2+硬度计算值ρ(CaCO3)';
COMMENT ON COLUMN geo_water_corrosion_process.so4_equiv_calculate IS '1/2SO42-含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.so4_molar_calculate IS '1/2SO42-摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.so4_hardness_calculate IS '1/2SO42-硬度计算值ρ(CaCO3)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_equiv_calculate IS 'CO2侵蚀含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_molar_calculate IS 'CO2侵蚀摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_hardness_calculate IS 'CO2侵蚀硬度计算值ρ(CaCO3)';
COMMENT ON COLUMN geo_water_corrosion_process.oh_equiv_calculate IS 'OH-含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.oh_molar_calculate IS 'OH-摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.oh_hardness_calculate IS 'OH-硬度计算值ρ(CaCO3)';
COMMENT ON COLUMN geo_water_corrosion_process.co3_equiv_calculate IS '1/2CO32-含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co3_molar_calculate IS '1/2CO32-摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co3_hardness_calculate IS '1/2CO32-硬度计算值ρ(CaCO3)';
COMMENT ON COLUMN geo_water_corrosion_process.nh4_equiv_calculate IS 'NH4+含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.nh4_molar_calculate IS 'NH4+摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.nh4_hardness_calculate IS 'NH4+硬度计算值ρ(CaCO3)';
COMMENT ON COLUMN geo_water_corrosion_process.corrosion_evaluation IS '腐蚀性评价结果';
COMMENT ON COLUMN geo_water_corrosion_process.tester_id IS '试验者用户ID';
COMMENT ON COLUMN geo_water_corrosion_process.reviewer_id IS '校审者用户ID';
COMMENT ON COLUMN geo_water_corrosion_process.test_date IS '试验日期';
COMMENT ON COLUMN geo_water_corrosion_process.remark IS '备注';
COMMENT ON COLUMN geo_water_corrosion_process.create_by IS '创建者';
COMMENT ON COLUMN geo_water_corrosion_process.create_time IS '创建时间';
COMMENT ON COLUMN geo_water_corrosion_process.update_by IS '更新者';
COMMENT ON COLUMN geo_water_corrosion_process.update_time IS '更新时间';
COMMENT ON COLUMN geo_water_corrosion_process.del_flag IS '删除标志(0存在 1删除)';

CREATE INDEX idx_water_corrosion_project_id ON geo_water_corrosion_process(project_id);
CREATE INDEX idx_water_corrosion_entrust_id ON geo_water_corrosion_process(entrust_id);
CREATE INDEX idx_water_corrosion_batch_id ON geo_water_corrosion_process(batch_id);
CREATE INDEX idx_water_corrosion_sample_id ON geo_water_corrosion_process(sample_id);
CREATE INDEX idx_water_corrosion_sample_no ON geo_water_corrosion_process(sample_no);
