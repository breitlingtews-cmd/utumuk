-- =====================================================
-- 土的易溶盐试验过程数据表（简易分析）(完整版)
-- 表名: geo_soil_soluble_salt_process
-- 整合来源: 20251230、20260206(add_soil_salt_co3_fields)
-- 整合时间: 2026-02-12
-- =====================================================

DROP TABLE IF EXISTS geo_soil_soluble_salt_process;
CREATE TABLE geo_soil_soluble_salt_process (
    id                      VARCHAR(32)     PRIMARY KEY,
    project_id              VARCHAR(32),
    entrust_id              VARCHAR(32),
    batch_id                VARCHAR(32),
    sample_id               VARCHAR(32),
    sample_no               VARCHAR(100),
    standard_type           VARCHAR(50),
    water_content           DECIMAL(10,4),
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
    -- HCO3甲基橙
    hco3_methyl_init_a      DECIMAL(10,4),
    hco3_methyl_final_a     DECIMAL(10,4),
    hco3_methyl_init_b      DECIMAL(10,4),
    hco3_methyl_final_b     DECIMAL(10,4),
    hco3_methyl_blank_init  DECIMAL(10,4),
    hco3_methyl_blank_final DECIMAL(10,4),
    hco3_methyl_molar       DECIMAL(10,5),
    hco3_methyl_equiv       VARCHAR(32),
    -- CO2游离
    co2_free_init_a         DECIMAL(10,4),
    co2_free_final_a        DECIMAL(10,4),
    co2_free_init_b         DECIMAL(10,4),
    co2_free_final_b        DECIMAL(10,4),
    co2_free_blank_init     DECIMAL(10,4),
    co2_free_blank_final    DECIMAL(10,4),
    co2_free_molar          DECIMAL(10,5),
    co2_free_equiv          VARCHAR(32),
    -- Cl-氯离子
    cl_init_a               DECIMAL(10,4),
    cl_final_a              DECIMAL(10,4),
    cl_init_b               DECIMAL(10,4),
    cl_final_b              DECIMAL(10,4),
    cl_blank_init           DECIMAL(10,4),
    cl_blank_final          DECIMAL(10,4),
    cl_molar                DECIMAL(10,5),
    cl_equiv                VARCHAR(32),
    -- 1/2总碱
    total_alkali_init_a     DECIMAL(10,4),
    total_alkali_final_a    DECIMAL(10,4),
    total_alkali_init_b     DECIMAL(10,4),
    total_alkali_final_b    DECIMAL(10,4),
    total_alkali_blank_init DECIMAL(10,4),
    total_alkali_blank_final DECIMAL(10,4),
    total_alkali_molar      DECIMAL(10,5),
    total_alkali_equiv      VARCHAR(32),
    -- 1/2Ca2+ 钙离子
    ca_init_a               DECIMAL(10,4),
    ca_final_a              DECIMAL(10,4),
    ca_init_b               DECIMAL(10,4),
    ca_final_b              DECIMAL(10,4),
    ca_blank_init           DECIMAL(10,4),
    ca_blank_final          DECIMAL(10,4),
    ca_molar                DECIMAL(10,5),
    ca_equiv                VARCHAR(32),
    -- 1/2Mg2+ 镁离子 (20260206新增滴定字段)
    mg_init_a               DECIMAL(16,6),
    mg_final_a              DECIMAL(16,6),
    mg_init_b               DECIMAL(16,6),
    mg_final_b              DECIMAL(16,6),
    mg_blank_init           DECIMAL(16,6),
    mg_blank_final          DECIMAL(16,6),
    mg_molar                DECIMAL(16,6),
    mg_equiv                VARCHAR(32),
    -- 1/2SO42- 硫酸根
    so4_init_a              DECIMAL(10,4),
    so4_final_a             DECIMAL(10,4),
    so4_init_b              DECIMAL(10,4),
    so4_final_b             DECIMAL(10,4),
    so4_blank_init          DECIMAL(10,4),
    so4_blank_final         DECIMAL(10,4),
    so4_molar               DECIMAL(10,5),
    so4_equiv               VARCHAR(32),
    -- 1/2CO32- 碳酸根 (20260206新增)
    co3_init_a              DECIMAL(16,6),
    co3_final_a             DECIMAL(16,6),
    co3_init_b              DECIMAL(16,6),
    co3_final_b             DECIMAL(16,6),
    co3_blank_init          DECIMAL(16,6),
    co3_blank_final         DECIMAL(16,6),
    co3_molar               DECIMAL(16,6),
    co3_equiv               VARCHAR(50),
    -- 离子结果值(20260206新增)
    co3_mmol_kg DECIMAL(16,6), co3_percent DECIMAL(16,6), co3_mg_kg DECIMAL(16,6),
    hco3_mmol_kg DECIMAL(16,6), hco3_percent DECIMAL(16,6), hco3_mg_kg DECIMAL(16,6),
    cl_mmol_kg DECIMAL(16,6), cl_percent DECIMAL(16,6), cl_mg_kg DECIMAL(16,6),
    so4_mmol_kg DECIMAL(16,6), so4_percent DECIMAL(16,6), so4_mg_kg DECIMAL(16,6),
    ca_mmol_kg DECIMAL(16,6), ca_percent DECIMAL(16,6), ca_mg_kg DECIMAL(16,6),
    mg_mmol_kg DECIMAL(16,6), mg_percent DECIMAL(16,6), mg_mg_kg DECIMAL(16,6),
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

COMMENT ON TABLE geo_soil_soluble_salt_process IS '土的易溶盐试验过程数据表（简易分析）';
COMMENT ON COLUMN geo_soil_soluble_salt_process.id IS '主键ID(UUID)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.project_id IS '项目ID';
COMMENT ON COLUMN geo_soil_soluble_salt_process.entrust_id IS '委托ID';
COMMENT ON COLUMN geo_soil_soluble_salt_process.batch_id IS '批次ID';
COMMENT ON COLUMN geo_soil_soluble_salt_process.sample_id IS '样品ID';
COMMENT ON COLUMN geo_soil_soluble_salt_process.sample_no IS '样品编号';
COMMENT ON COLUMN geo_soil_soluble_salt_process.standard_type IS '执行标准';
COMMENT ON COLUMN geo_soil_soluble_salt_process.water_content IS '风干试样含水率ω(%)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ph_temperature IS 'PH温度(℃)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ph_value IS 'PH值N';
COMMENT ON COLUMN geo_soil_soluble_salt_process.mg_equiv IS '1/2Mg2+当量(mg/L)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co3_equiv IS '1/2CO32-碳酸根当量';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co3_mmol_kg IS 'CO32- b(mmol/kg土)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co3_percent IS 'CO32- 百分比(%)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co3_mg_kg IS 'CO32- mg/kg土';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_mmol_kg IS 'HCO3- b(mmol/kg土)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_percent IS 'HCO3- 百分比(%)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_mg_kg IS 'HCO3- mg/kg土';
COMMENT ON COLUMN geo_soil_soluble_salt_process.cl_mmol_kg IS 'Cl- b(mmol/kg土)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.cl_percent IS 'Cl- 百分比(%)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.cl_mg_kg IS 'Cl- mg/kg土';
COMMENT ON COLUMN geo_soil_soluble_salt_process.so4_mmol_kg IS 'SO42- b(mmol/kg土)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.so4_percent IS 'SO42- 百分比(%)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.so4_mg_kg IS 'SO42- mg/kg土';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ca_mmol_kg IS 'Ca2+ b(mmol/kg土)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ca_percent IS 'Ca2+ 百分比(%)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ca_mg_kg IS 'Ca2+ mg/kg土';
COMMENT ON COLUMN geo_soil_soluble_salt_process.mg_mmol_kg IS 'Mg2+ b(mmol/kg土)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.mg_percent IS 'Mg2+ 百分比(%)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.mg_mg_kg IS 'Mg2+ mg/kg土';
COMMENT ON COLUMN geo_soil_soluble_salt_process.tester_id IS '试验者用户ID';
COMMENT ON COLUMN geo_soil_soluble_salt_process.reviewer_id IS '校审者用户ID';
COMMENT ON COLUMN geo_soil_soluble_salt_process.test_date IS '试验日期';
COMMENT ON COLUMN geo_soil_soluble_salt_process.remark IS '备注';
COMMENT ON COLUMN geo_soil_soluble_salt_process.create_by IS '创建者';
COMMENT ON COLUMN geo_soil_soluble_salt_process.create_time IS '创建时间';
COMMENT ON COLUMN geo_soil_soluble_salt_process.update_by IS '更新者';
COMMENT ON COLUMN geo_soil_soluble_salt_process.update_time IS '更新时间';
COMMENT ON COLUMN geo_soil_soluble_salt_process.del_flag IS '删除标志(0存在 1删除)';

CREATE INDEX idx_soil_salt_project_id ON geo_soil_soluble_salt_process(project_id);
CREATE INDEX idx_soil_salt_entrust_id ON geo_soil_soluble_salt_process(entrust_id);
CREATE INDEX idx_soil_salt_batch_id ON geo_soil_soluble_salt_process(batch_id);
CREATE INDEX idx_soil_salt_sample_id ON geo_soil_soluble_salt_process(sample_id);
CREATE INDEX idx_soil_salt_sample_no ON geo_soil_soluble_salt_process(sample_no);
