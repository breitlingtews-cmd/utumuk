-- 水腐蚀性过程数据表新增计算字段
-- 为存储"含量 mg/L (_equiv_calculate)"、"摩尔含量 mmol/L (_molar_calculate)"和"硬度 (_hardness_calculate)"的计算结果
-- 日期: 2026-02-06
-- 数据库: PostgreSQL

-- HCO3酚酞
ALTER TABLE geo_water_corrosion_process ADD COLUMN hco3_phenol_equiv_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN hco3_phenol_molar_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN hco3_phenol_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_equiv_calculate IS 'HCO3酚酞含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_molar_calculate IS 'HCO3酚酞摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_hardness_calculate IS 'HCO3酚酞硬度计算值ρ(CaCO3)';

-- HCO3甲基橙
ALTER TABLE geo_water_corrosion_process ADD COLUMN hco3_methyl_equiv_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN hco3_methyl_molar_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN hco3_methyl_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_equiv_calculate IS 'HCO3甲基橙含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_molar_calculate IS 'HCO3甲基橙摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_hardness_calculate IS 'HCO3甲基橙硬度计算值ρ(CaCO3)';

-- CO2游离
ALTER TABLE geo_water_corrosion_process ADD COLUMN co2_free_equiv_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN co2_free_molar_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN co2_free_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_equiv_calculate IS 'CO2游离含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_molar_calculate IS 'CO2游离摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_hardness_calculate IS 'CO2游离硬度计算值ρ(CaCO3)';

-- Cl-氯离子
ALTER TABLE geo_water_corrosion_process ADD COLUMN cl_equiv_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN cl_molar_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN cl_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.cl_equiv_calculate IS 'Cl-含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.cl_molar_calculate IS 'Cl-摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.cl_hardness_calculate IS 'Cl-硬度计算值ρ(CaCO3)';

-- 1/2总碱
ALTER TABLE geo_water_corrosion_process ADD COLUMN total_alkali_equiv_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN total_alkali_molar_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN total_alkali_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_equiv_calculate IS '1/2总碱含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_molar_calculate IS '1/2总碱摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_hardness_calculate IS '1/2总碱硬度计算值ρ(CaCO3)';

-- 1/2Ca2+钙离子
ALTER TABLE geo_water_corrosion_process ADD COLUMN ca_equiv_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN ca_molar_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN ca_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.ca_equiv_calculate IS '1/2Ca2+含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.ca_molar_calculate IS '1/2Ca2+摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.ca_hardness_calculate IS '1/2Ca2+硬度计算值ρ(CaCO3)';

-- 1/2Mg2+镁离子
ALTER TABLE geo_water_corrosion_process ADD COLUMN mg_equiv_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN mg_molar_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN mg_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.mg_equiv_calculate IS '1/2Mg2+含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.mg_molar_calculate IS '1/2Mg2+摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.mg_hardness_calculate IS '1/2Mg2+硬度计算值ρ(CaCO3)';

-- 1/2SO42-硫酸根
ALTER TABLE geo_water_corrosion_process ADD COLUMN so4_equiv_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN so4_molar_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN so4_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.so4_equiv_calculate IS '1/2SO42-含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.so4_molar_calculate IS '1/2SO42-摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.so4_hardness_calculate IS '1/2SO42-硬度计算值ρ(CaCO3)';

-- CO2侵蚀
ALTER TABLE geo_water_corrosion_process ADD COLUMN co2_corr_equiv_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN co2_corr_molar_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN co2_corr_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_equiv_calculate IS 'CO2侵蚀含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_molar_calculate IS 'CO2侵蚀摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_hardness_calculate IS 'CO2侵蚀硬度计算值ρ(CaCO3)';

-- OH-氢氧根
ALTER TABLE geo_water_corrosion_process ADD COLUMN oh_equiv_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN oh_molar_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN oh_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.oh_equiv_calculate IS 'OH-含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.oh_molar_calculate IS 'OH-摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.oh_hardness_calculate IS 'OH-硬度计算值ρ(CaCO3)';

-- 1/2CO32-碳酸根
ALTER TABLE geo_water_corrosion_process ADD COLUMN co3_equiv_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN co3_molar_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN co3_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.co3_equiv_calculate IS '1/2CO32-含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co3_molar_calculate IS '1/2CO32-摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.co3_hardness_calculate IS '1/2CO32-硬度计算值ρ(CaCO3)';

-- NH4+铵离子
ALTER TABLE geo_water_corrosion_process ADD COLUMN nh4_equiv_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN nh4_molar_calculate DECIMAL(18,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN nh4_hardness_calculate DECIMAL(18,6);
COMMENT ON COLUMN geo_water_corrosion_process.nh4_equiv_calculate IS 'NH4+含量计算值(mg/L)';
COMMENT ON COLUMN geo_water_corrosion_process.nh4_molar_calculate IS 'NH4+摩尔含量计算值(mmol/L)';
COMMENT ON COLUMN geo_water_corrosion_process.nh4_hardness_calculate IS 'NH4+硬度计算值ρ(CaCO3)';
