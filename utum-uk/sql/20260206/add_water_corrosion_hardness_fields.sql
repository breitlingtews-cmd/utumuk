-- 水腐蚀性过程数据表新增硬度计算字段
-- 为存储"硬度 ρ(CaCO₃) (_hardness_calculate)"的计算结果
-- 日期: 2026-02-06
-- 数据库: PostgreSQL
-- 注意: equiv_calculate 和 molar_calculate 字段已存在，此脚本只添加 hardness_calculate 字段

-- HCO3酚酞
ALTER TABLE geo_water_corrosion_process ADD COLUMN hco3_phenol_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_hardness_calculate IS 'HCO3酚酞硬度计算值ρ(CaCO3)';

-- HCO3甲基橙
ALTER TABLE geo_water_corrosion_process ADD COLUMN hco3_methyl_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_hardness_calculate IS 'HCO3甲基橙硬度计算值ρ(CaCO3)';

-- CO2游离
ALTER TABLE geo_water_corrosion_process ADD COLUMN co2_free_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_hardness_calculate IS 'CO2游离硬度计算值ρ(CaCO3)';

-- Cl-氯离子
ALTER TABLE geo_water_corrosion_process ADD COLUMN cl_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.cl_hardness_calculate IS 'Cl-硬度计算值ρ(CaCO3)';

-- 1/2总碱
ALTER TABLE geo_water_corrosion_process ADD COLUMN total_alkali_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_hardness_calculate IS '1/2总碱硬度计算值ρ(CaCO3)';

-- 1/2Ca2+钙离子
ALTER TABLE geo_water_corrosion_process ADD COLUMN ca_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.ca_hardness_calculate IS '1/2Ca2+硬度计算值ρ(CaCO3)';

-- 1/2Mg2+镁离子
ALTER TABLE geo_water_corrosion_process ADD COLUMN mg_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.mg_hardness_calculate IS '1/2Mg2+硬度计算值ρ(CaCO3)';

-- 1/2SO42-硫酸根
ALTER TABLE geo_water_corrosion_process ADD COLUMN so4_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.so4_hardness_calculate IS '1/2SO42-硬度计算值ρ(CaCO3)';

-- CO2侵蚀
ALTER TABLE geo_water_corrosion_process ADD COLUMN co2_corr_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_hardness_calculate IS 'CO2侵蚀硬度计算值ρ(CaCO3)';

-- OH-氢氧根
ALTER TABLE geo_water_corrosion_process ADD COLUMN oh_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.oh_hardness_calculate IS 'OH-硬度计算值ρ(CaCO3)';

-- 1/2CO32-碳酸根
ALTER TABLE geo_water_corrosion_process ADD COLUMN co3_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.co3_hardness_calculate IS '1/2CO32-硬度计算值ρ(CaCO3)';

-- NH4+铵离子
ALTER TABLE geo_water_corrosion_process ADD COLUMN nh4_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.nh4_hardness_calculate IS 'NH4+硬度计算值ρ(CaCO3)';
