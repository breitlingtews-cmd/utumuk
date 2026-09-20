-- 为 geo_soil_soluble_salt_process 表添加 1/2CO32- 碳酸根离子字段 和 1/2Mg2+ 镁离子字段
-- 执行日期: 2026-02-06
-- 数据库: PostgreSQL

-- ========== 第一部分：添加滴定过程数据字段 ==========

-- 添加 1/2CO32- 碳酸根字段
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS co3_init_a DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS co3_final_a DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS co3_init_b DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS co3_final_b DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS co3_blank_init DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS co3_blank_final DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS co3_molar DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS co3_equiv VARCHAR(50) DEFAULT NULL;

-- 添加 1/2Mg2+ 镁离子滴定字段
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS mg_init_a DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS mg_final_a DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS mg_init_b DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS mg_final_b DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS mg_blank_init DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS mg_blank_final DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS mg_molar DECIMAL(16,6) DEFAULT NULL;

-- ========== 第二部分：添加离子结果值字段（用于报表） ==========

-- CO32- 碳酸根结果值
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS co3_mmol_kg DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS co3_percent DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS co3_mg_kg DECIMAL(16,6) DEFAULT NULL;

-- HCO3- 碳酸氢根结果值
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS hco3_mmol_kg DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS hco3_percent DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS hco3_mg_kg DECIMAL(16,6) DEFAULT NULL;

-- Cl- 氯离子结果值
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS cl_mmol_kg DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS cl_percent DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS cl_mg_kg DECIMAL(16,6) DEFAULT NULL;

-- SO42- 硫酸根结果值
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS so4_mmol_kg DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS so4_percent DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS so4_mg_kg DECIMAL(16,6) DEFAULT NULL;

-- Ca2+ 钙离子结果值
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS ca_mmol_kg DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS ca_percent DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS ca_mg_kg DECIMAL(16,6) DEFAULT NULL;

-- Mg2+ 镁离子结果值
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS mg_mmol_kg DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS mg_percent DECIMAL(16,6) DEFAULT NULL;
ALTER TABLE geo_soil_soluble_salt_process ADD COLUMN IF NOT EXISTS mg_mg_kg DECIMAL(16,6) DEFAULT NULL;

-- ========== 第三部分：添加字段注释 ==========

-- 滴定过程数据注释
COMMENT ON COLUMN geo_soil_soluble_salt_process.co3_init_a IS '1/2CO32-碳酸根 初读数A';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co3_final_a IS '1/2CO32-碳酸根 终读数A';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co3_init_b IS '1/2CO32-碳酸根 初读数B';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co3_final_b IS '1/2CO32-碳酸根 终读数B';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co3_blank_init IS '1/2CO32-碳酸根 空白初读数';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co3_blank_final IS '1/2CO32-碳酸根 空白终读数';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co3_molar IS '1/2CO32-碳酸根 摩尔浓度';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co3_equiv IS '1/2CO32-碳酸根 当量';
COMMENT ON COLUMN geo_soil_soluble_salt_process.mg_init_a IS '1/2Mg2+镁离子 初读数A';
COMMENT ON COLUMN geo_soil_soluble_salt_process.mg_final_a IS '1/2Mg2+镁离子 终读数A';
COMMENT ON COLUMN geo_soil_soluble_salt_process.mg_init_b IS '1/2Mg2+镁离子 初读数B';
COMMENT ON COLUMN geo_soil_soluble_salt_process.mg_final_b IS '1/2Mg2+镁离子 终读数B';
COMMENT ON COLUMN geo_soil_soluble_salt_process.mg_blank_init IS '1/2Mg2+镁离子 空白初读数';
COMMENT ON COLUMN geo_soil_soluble_salt_process.mg_blank_final IS '1/2Mg2+镁离子 空白终读数';
COMMENT ON COLUMN geo_soil_soluble_salt_process.mg_molar IS '1/2Mg2+镁离子 摩尔浓度';

-- 结果值注释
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
