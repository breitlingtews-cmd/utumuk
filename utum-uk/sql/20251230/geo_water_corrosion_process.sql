-- 水腐蚀性试验过程数据表
-- 参考: 水工-原始记录表S(水腐蚀性）.xls Sheet1 (2)
-- 创建时间: 2025-12-29

DROP TABLE IF EXISTS geo_water_corrosion_process;
CREATE TABLE geo_water_corrosion_process (
    id                      VARCHAR(32)     PRIMARY KEY,
    project_id              VARCHAR(32),
    entrust_id              VARCHAR(32),
    batch_id                VARCHAR(32),
    sample_id               VARCHAR(32),
    sample_no               VARCHAR(100),
    
    -- PH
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
    
    -- 1/2Mg2+ 镁离子
    mg_init_a               DECIMAL(10,4),
    mg_final_a              DECIMAL(10,4),
    mg_init_b               DECIMAL(10,4),
    mg_final_b              DECIMAL(10,4),
    mg_blank_init           DECIMAL(10,4),
    mg_blank_final          DECIMAL(10,4),
    mg_molar                DECIMAL(10,5),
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
    
    -- CO2侵蚀
    co2_corr_init_a         DECIMAL(10,4),
    co2_corr_final_a        DECIMAL(10,4),
    co2_corr_init_b         DECIMAL(10,4),
    co2_corr_final_b        DECIMAL(10,4),
    co2_corr_blank_init     DECIMAL(10,4),
    co2_corr_blank_final    DECIMAL(10,4),
    co2_corr_molar          DECIMAL(10,5),
    co2_corr_equiv          VARCHAR(32),
    
    -- OH- 氢氧根
    oh_init_a               DECIMAL(10,4),
    oh_final_a              DECIMAL(10,4),
    oh_init_b               DECIMAL(10,4),
    oh_final_b              DECIMAL(10,4),
    oh_blank_init           DECIMAL(10,4),
    oh_blank_final          DECIMAL(10,4),
    oh_molar                DECIMAL(10,5),
    oh_equiv                VARCHAR(32),
    
    -- 1/2CO32- 碳酸根
    co3_init_a              DECIMAL(10,4),
    co3_final_a             DECIMAL(10,4),
    co3_init_b              DECIMAL(10,4),
    co3_final_b             DECIMAL(10,4),
    co3_blank_init          DECIMAL(10,4),
    co3_blank_final         DECIMAL(10,4),
    co3_molar               DECIMAL(10,5),
    co3_equiv               VARCHAR(32),
    
    -- NH4+ 铵离子
    nh4_absorbance          DECIMAL(10,4),
    nh4_content             DECIMAL(10,4),
    nh4_molar               DECIMAL(10,5),
    nh4_equiv               VARCHAR(32),
    
    -- 腐蚀性评价结果
    corrosion_evaluation    VARCHAR(500),
    
    -- 试验人员信息
    tester_id               BIGINT,
    reviewer_id             BIGINT,
    test_date               DATE,
    
    -- 其他
    remark                  VARCHAR(500),
    
    -- 系统字段
    create_by               VARCHAR(64),
    create_time             TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    update_by               VARCHAR(64),
    update_time             TIMESTAMP,
    del_flag                CHAR(1)         DEFAULT '0'
);

-- 添加表注释
COMMENT ON TABLE geo_water_corrosion_process IS '水腐蚀性试验过程数据表';

-- 添加字段注释
COMMENT ON COLUMN geo_water_corrosion_process.id IS '主键ID(UUID)';
COMMENT ON COLUMN geo_water_corrosion_process.project_id IS '项目ID';
COMMENT ON COLUMN geo_water_corrosion_process.entrust_id IS '委托ID';
COMMENT ON COLUMN geo_water_corrosion_process.batch_id IS '批次ID';
COMMENT ON COLUMN geo_water_corrosion_process.sample_id IS '样品ID';
COMMENT ON COLUMN geo_water_corrosion_process.sample_no IS '样品编号';

-- PH
COMMENT ON COLUMN geo_water_corrosion_process.ph_temperature IS 'PH温度(℃)';
COMMENT ON COLUMN geo_water_corrosion_process.ph_value IS 'PH值';

-- HCO3酚酞
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_init_a IS 'HCO3酚酞-平行样A初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_final_a IS 'HCO3酚酞-平行样A终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_init_b IS 'HCO3酚酞-平行样B初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_final_b IS 'HCO3酚酞-平行样B终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_blank_init IS 'HCO3酚酞-空白初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_blank_final IS 'HCO3酚酞-空白终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_molar IS 'HCO3酚酞-(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_equiv IS 'HCO3酚酞-(1/2)B2+当量(mg/L)';

-- HCO3甲基橙
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_init_a IS 'HCO3甲基橙-平行样A初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_final_a IS 'HCO3甲基橙-平行样A终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_init_b IS 'HCO3甲基橙-平行样B初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_final_b IS 'HCO3甲基橙-平行样B终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_blank_init IS 'HCO3甲基橙-空白初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_blank_final IS 'HCO3甲基橙-空白终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_molar IS 'HCO3甲基橙-(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_equiv IS 'HCO3甲基橙-(1/2)B2+当量(mg/L)';

-- CO2游离
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_init_a IS 'CO2游离-平行样A初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_final_a IS 'CO2游离-平行样A终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_init_b IS 'CO2游离-平行样B初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_final_b IS 'CO2游离-平行样B终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_blank_init IS 'CO2游离-空白初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_blank_final IS 'CO2游离-空白终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_molar IS 'CO2游离-(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_equiv IS 'CO2游离-(1/2)B2+当量(mg/L)';

-- Cl-氯离子
COMMENT ON COLUMN geo_water_corrosion_process.cl_init_a IS 'Cl-平行样A初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.cl_final_a IS 'Cl-平行样A终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.cl_init_b IS 'Cl-平行样B初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.cl_final_b IS 'Cl-平行样B终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.cl_blank_init IS 'Cl-空白初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.cl_blank_final IS 'Cl-空白终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.cl_molar IS 'Cl--(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.cl_equiv IS 'Cl--(1/2)B2+当量(mg/L)';

-- 1/2总碱
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_init_a IS '1/2总碱-平行样A初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_final_a IS '1/2总碱-平行样A终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_init_b IS '1/2总碱-平行样B初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_final_b IS '1/2总碱-平行样B终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_blank_init IS '1/2总碱-空白初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_blank_final IS '1/2总碱-空白终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_molar IS '1/2总碱-(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_equiv IS '1/2总碱-(1/2)B2+当量(mg/L)';

-- 1/2Ca2+ 钙离子
COMMENT ON COLUMN geo_water_corrosion_process.ca_init_a IS '1/2Ca2+-平行样A初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.ca_final_a IS '1/2Ca2+-平行样A终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.ca_init_b IS '1/2Ca2+-平行样B初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.ca_final_b IS '1/2Ca2+-平行样B终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.ca_blank_init IS '1/2Ca2+-空白初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.ca_blank_final IS '1/2Ca2+-空白终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.ca_molar IS '1/2Ca2+-(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.ca_equiv IS '1/2Ca2+-(1/2)B2+当量(mg/L)';

-- 1/2Mg2+ 镁离子
COMMENT ON COLUMN geo_water_corrosion_process.mg_init_a IS '1/2Mg2+-平行样A初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.mg_final_a IS '1/2Mg2+-平行样A终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.mg_init_b IS '1/2Mg2+-平行样B初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.mg_final_b IS '1/2Mg2+-平行样B终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.mg_blank_init IS '1/2Mg2+-空白初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.mg_blank_final IS '1/2Mg2+-空白终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.mg_molar IS '1/2Mg2+-(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.mg_equiv IS '1/2Mg2+-(1/2)B2+当量(mg/L)';

-- 1/2SO42- 硫酸根
COMMENT ON COLUMN geo_water_corrosion_process.so4_init_a IS '1/2SO42--平行样A初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.so4_final_a IS '1/2SO42--平行样A终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.so4_init_b IS '1/2SO42--平行样B初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.so4_final_b IS '1/2SO42--平行样B终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.so4_blank_init IS '1/2SO42--空白初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.so4_blank_final IS '1/2SO42--空白终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.so4_molar IS '1/2SO42--(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.so4_equiv IS '1/2SO42--(1/2)B2+当量(mg/L)';

-- CO2侵蚀
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_init_a IS 'CO2侵蚀-平行样A初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_final_a IS 'CO2侵蚀-平行样A终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_init_b IS 'CO2侵蚀-平行样B初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_final_b IS 'CO2侵蚀-平行样B终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_blank_init IS 'CO2侵蚀-空白初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_blank_final IS 'CO2侵蚀-空白终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_molar IS 'CO2侵蚀-(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_equiv IS 'CO2侵蚀-(1/2)B2+当量(mg/L)';

-- OH- 氢氧根
COMMENT ON COLUMN geo_water_corrosion_process.oh_init_a IS 'OH--平行样A初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.oh_final_a IS 'OH--平行样A终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.oh_init_b IS 'OH--平行样B初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.oh_final_b IS 'OH--平行样B终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.oh_blank_init IS 'OH--空白初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.oh_blank_final IS 'OH--空白终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.oh_molar IS 'OH--(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.oh_equiv IS 'OH--(1/2)B2+当量(mg/L)';

-- 1/2CO32- 碳酸根
COMMENT ON COLUMN geo_water_corrosion_process.co3_init_a IS '1/2CO32--平行样A初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co3_final_a IS '1/2CO32--平行样A终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co3_init_b IS '1/2CO32--平行样B初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co3_final_b IS '1/2CO32--平行样B终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co3_blank_init IS '1/2CO32--空白初读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co3_blank_final IS '1/2CO32--空白终读数(ml)';
COMMENT ON COLUMN geo_water_corrosion_process.co3_molar IS '1/2CO32--(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co3_equiv IS '1/2CO32--(1/2)B2+当量(mg/L)';

-- NH4+ 铵离子
COMMENT ON COLUMN geo_water_corrosion_process.nh4_absorbance IS 'NH4+-吸光度A';
COMMENT ON COLUMN geo_water_corrosion_process.nh4_content IS 'NH4+-含量(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.nh4_molar IS 'NH4+-(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.nh4_equiv IS 'NH4+-(1/2)B2+当量(mg/L)';

-- 其他字段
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

-- 创建索引
CREATE INDEX idx_water_corrosion_project_id ON geo_water_corrosion_process(project_id);
CREATE INDEX idx_water_corrosion_entrust_id ON geo_water_corrosion_process(entrust_id);
CREATE INDEX idx_water_corrosion_batch_id ON geo_water_corrosion_process(batch_id);
CREATE INDEX idx_water_corrosion_sample_id ON geo_water_corrosion_process(sample_id);
CREATE INDEX idx_water_corrosion_sample_no ON geo_water_corrosion_process(sample_no);
