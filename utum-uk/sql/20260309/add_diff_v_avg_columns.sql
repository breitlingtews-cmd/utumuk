-- 水腐蚀性过程数据表 添加各项目差量V平均字段
-- 2026-03-09

ALTER TABLE geo_water_corrosion_process 
  ADD COLUMN hco3_phenol_diff_v_avg NUMERIC(18,6) DEFAULT NULL,
  ADD COLUMN hco3_methyl_diff_v_avg NUMERIC(18,6) DEFAULT NULL,
  ADD COLUMN co2_free_diff_v_avg NUMERIC(18,6) DEFAULT NULL,
  ADD COLUMN cl_diff_v_avg NUMERIC(18,6) DEFAULT NULL,
  ADD COLUMN total_alkali_diff_v_avg NUMERIC(18,6) DEFAULT NULL,
  ADD COLUMN ca_diff_v_avg NUMERIC(18,6) DEFAULT NULL,
  ADD COLUMN mg_diff_v_avg NUMERIC(18,6) DEFAULT NULL,
  ADD COLUMN so4_diff_v_avg NUMERIC(18,6) DEFAULT NULL,
  ADD COLUMN co2_corr_diff_v_avg NUMERIC(18,6) DEFAULT NULL,
  ADD COLUMN oh_diff_v_avg NUMERIC(18,6) DEFAULT NULL,
  ADD COLUMN co3_diff_v_avg NUMERIC(18,6) DEFAULT NULL;

COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_diff_v_avg IS 'HCO3酚酞差量V平均';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_diff_v_avg IS 'HCO3甲基橙差量V平均';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_diff_v_avg IS 'CO2游离差量V平均';
COMMENT ON COLUMN geo_water_corrosion_process.cl_diff_v_avg IS 'Cl-差量V平均';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_diff_v_avg IS '1/2总碱差量V平均';
COMMENT ON COLUMN geo_water_corrosion_process.ca_diff_v_avg IS '1/2Ca2+差量V平均';
COMMENT ON COLUMN geo_water_corrosion_process.mg_diff_v_avg IS '1/2Mg2+差量V平均';
COMMENT ON COLUMN geo_water_corrosion_process.so4_diff_v_avg IS '1/2SO42-差量V平均';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_diff_v_avg IS 'CO2侵蚀差量V平均';
COMMENT ON COLUMN geo_water_corrosion_process.oh_diff_v_avg IS 'OH-差量V平均';
COMMENT ON COLUMN geo_water_corrosion_process.co3_diff_v_avg IS '1/2CO32-差量V平均';
