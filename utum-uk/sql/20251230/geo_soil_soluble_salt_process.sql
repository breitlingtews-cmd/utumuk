-- 土的易溶盐试验过程数据表（简易分析）
-- 参考: 水工-原始记录表S(水腐蚀性）.xls - 土的易溶盐试验原始记录表
-- 创建时间: 2025-12-30
-- 注：风干试样质量ms=100g、浸出液纯水体积VW=500ml、吸取浸出液体积Vs=50ml 为固定常量

DROP TABLE IF EXISTS geo_soil_soluble_salt_process;
CREATE TABLE geo_soil_soluble_salt_process (
    id                      VARCHAR(32)     PRIMARY KEY,
    project_id              VARCHAR(32),
    entrust_id              VARCHAR(32),
    batch_id                VARCHAR(32),
    sample_id               VARCHAR(32),
    sample_no               VARCHAR(100),
    
    -- 表头信息
    standard_type           VARCHAR(50),
    water_content           DECIMAL(10,4),
    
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
COMMENT ON TABLE geo_soil_soluble_salt_process IS '土的易溶盐试验过程数据表（简易分析）';

-- 添加字段注释
COMMENT ON COLUMN geo_soil_soluble_salt_process.id IS '主键ID(UUID)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.project_id IS '项目ID';
COMMENT ON COLUMN geo_soil_soluble_salt_process.entrust_id IS '委托ID';
COMMENT ON COLUMN geo_soil_soluble_salt_process.batch_id IS '批次ID';
COMMENT ON COLUMN geo_soil_soluble_salt_process.sample_id IS '样品ID';
COMMENT ON COLUMN geo_soil_soluble_salt_process.sample_no IS '样品编号';

-- 表头信息
COMMENT ON COLUMN geo_soil_soluble_salt_process.standard_type IS '执行标准(GB/T 50123-2019、JTG3430-2020、TB 10102-2010)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.water_content IS '风干试样含水率ω(%)';

-- PH
COMMENT ON COLUMN geo_soil_soluble_salt_process.ph_temperature IS 'PH温度(℃)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ph_value IS 'PH值N';

-- HCO3酚酞
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_phenol_init_a IS 'HCO3酚酞-平行样A初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_phenol_final_a IS 'HCO3酚酞-平行样A终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_phenol_init_b IS 'HCO3酚酞-平行样B初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_phenol_final_b IS 'HCO3酚酞-平行样B终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_phenol_blank_init IS 'HCO3酚酞-空白VK初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_phenol_blank_final IS 'HCO3酚酞-空白VK终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_phenol_molar IS 'HCO3酚酞-(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_phenol_equiv IS 'HCO3酚酞-(1/2)B2+当量(mg/L)';

-- HCO3甲基橙
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_methyl_init_a IS 'HCO3甲基橙-平行样A初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_methyl_final_a IS 'HCO3甲基橙-平行样A终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_methyl_init_b IS 'HCO3甲基橙-平行样B初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_methyl_final_b IS 'HCO3甲基橙-平行样B终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_methyl_blank_init IS 'HCO3甲基橙-空白VK初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_methyl_blank_final IS 'HCO3甲基橙-空白VK终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_methyl_molar IS 'HCO3甲基橙-(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_methyl_equiv IS 'HCO3甲基橙-(1/2)B2+当量(mg/L)';

-- CO2游离
COMMENT ON COLUMN geo_soil_soluble_salt_process.co2_free_init_a IS 'CO2游离-平行样A初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co2_free_final_a IS 'CO2游离-平行样A终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co2_free_init_b IS 'CO2游离-平行样B初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co2_free_final_b IS 'CO2游离-平行样B终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co2_free_blank_init IS 'CO2游离-空白VK初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co2_free_blank_final IS 'CO2游离-空白VK终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co2_free_molar IS 'CO2游离-(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co2_free_equiv IS 'CO2游离-(1/2)B2+当量(mg/L)';

-- Cl-氯离子
COMMENT ON COLUMN geo_soil_soluble_salt_process.cl_init_a IS 'Cl--平行样A初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.cl_final_a IS 'Cl--平行样A终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.cl_init_b IS 'Cl--平行样B初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.cl_final_b IS 'Cl--平行样B终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.cl_blank_init IS 'Cl--空白VK初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.cl_blank_final IS 'Cl--空白VK终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.cl_molar IS 'Cl--(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.cl_equiv IS 'Cl--(1/2)B2+当量(mg/L)';

-- 1/2总碱
COMMENT ON COLUMN geo_soil_soluble_salt_process.total_alkali_init_a IS '1/2总碱-平行样A初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.total_alkali_final_a IS '1/2总碱-平行样A终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.total_alkali_init_b IS '1/2总碱-平行样B初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.total_alkali_final_b IS '1/2总碱-平行样B终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.total_alkali_blank_init IS '1/2总碱-空白VK初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.total_alkali_blank_final IS '1/2总碱-空白VK终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.total_alkali_molar IS '1/2总碱-(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.total_alkali_equiv IS '1/2总碱-(1/2)B2+当量(mg/L)';

-- 1/2Ca2+ 钙离子
COMMENT ON COLUMN geo_soil_soluble_salt_process.ca_init_a IS '1/2Ca2+-平行样A初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ca_final_a IS '1/2Ca2+-平行样A终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ca_init_b IS '1/2Ca2+-平行样B初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ca_final_b IS '1/2Ca2+-平行样B终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ca_blank_init IS '1/2Ca2+-空白VK初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ca_blank_final IS '1/2Ca2+-空白VK终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ca_molar IS '1/2Ca2+-(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ca_equiv IS '1/2Ca2+-(1/2)B2+当量(mg/L)';

-- 1/2Mg2+ 镁离子（根据图片，镁离子只有当量字段，由计算得出）
COMMENT ON COLUMN geo_soil_soluble_salt_process.mg_equiv IS '1/2Mg2+-(1/2)B2+当量(mg/L)，由1/2总碱-1/2Ca2+计算得出';

-- 1/2SO42- 硫酸根
COMMENT ON COLUMN geo_soil_soluble_salt_process.so4_init_a IS '1/2SO42--平行样A初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.so4_final_a IS '1/2SO42--平行样A终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.so4_init_b IS '1/2SO42--平行样B初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.so4_final_b IS '1/2SO42--平行样B终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.so4_blank_init IS '1/2SO42--空白VK初读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.so4_blank_final IS '1/2SO42--空白VK终读数(ml)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.so4_molar IS '1/2SO42--(1/2)B2+摩尔浓度(mol/L)';
COMMENT ON COLUMN geo_soil_soluble_salt_process.so4_equiv IS '1/2SO42--(1/2)B2+当量(mg/L)';

-- 其他字段
COMMENT ON COLUMN geo_soil_soluble_salt_process.tester_id IS '试验者用户ID';
COMMENT ON COLUMN geo_soil_soluble_salt_process.reviewer_id IS '校审者用户ID';
COMMENT ON COLUMN geo_soil_soluble_salt_process.test_date IS '试验日期';
COMMENT ON COLUMN geo_soil_soluble_salt_process.remark IS '备注';
COMMENT ON COLUMN geo_soil_soluble_salt_process.create_by IS '创建者';
COMMENT ON COLUMN geo_soil_soluble_salt_process.create_time IS '创建时间';
COMMENT ON COLUMN geo_soil_soluble_salt_process.update_by IS '更新者';
COMMENT ON COLUMN geo_soil_soluble_salt_process.update_time IS '更新时间';
COMMENT ON COLUMN geo_soil_soluble_salt_process.del_flag IS '删除标志(0存在 1删除)';

-- 创建索引
CREATE INDEX idx_soil_salt_project_id ON geo_soil_soluble_salt_process(project_id);
CREATE INDEX idx_soil_salt_entrust_id ON geo_soil_soluble_salt_process(entrust_id);
CREATE INDEX idx_soil_salt_batch_id ON geo_soil_soluble_salt_process(batch_id);
CREATE INDEX idx_soil_salt_sample_id ON geo_soil_soluble_salt_process(sample_id);
CREATE INDEX idx_soil_salt_sample_no ON geo_soil_soluble_salt_process(sample_no);
