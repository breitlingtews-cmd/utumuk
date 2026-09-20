-- =====================================================
-- 土工试验原始记录表增加字段脚本
-- 为 uk_project_soil_test_geo_original 表添加模版2新增的14个字段
-- 作者: viewer
-- 日期: 2026-01-30
-- =====================================================

-- 0. 固结系数字段（两个模版共有，之前遗漏）
ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS cv100 NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.cv100 IS '固结系数(固结荷重100kPa) (时间平方/min)';

ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS cv200 NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.cv200 IS '固结系数(固结荷重200kPa) (时间平方/min)';

-- 1. 三轴(UU)试验相关字段
ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS triaxial_uu_cohesion_cu NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.triaxial_uu_cohesion_cu IS '三轴UU凝聚力Cu (kPa)';

ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS triaxial_uu_friction_angle NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.triaxial_uu_friction_angle IS '三轴UU内摩擦角Φu (度)';

-- 2. 无侧限压缩试验相关字段
ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS unconfined_strength_undisturbed NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.unconfined_strength_undisturbed IS '无侧限抗压强度(原状)qu (kPa)';

ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS unconfined_strength_remolded NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.unconfined_strength_remolded IS '无侧限抗压强度(重塑)qu'' (kPa)';

ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS sensitivity_st NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.sensitivity_st IS '灵敏度St';

-- 3. 界限粒径相关字段
ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS effective_diameter_d10 NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.effective_diameter_d10 IS '有效粒径d10 (mm)';

ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS average_diameter_d50 NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.average_diameter_d50 IS '平均粒径d50 (mm)';

ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS limiting_diameter_d60 NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.limiting_diameter_d60 IS '限制粒径d60 (mm)';

ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS uniformity_coeff_cu NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.uniformity_coeff_cu IS '不均匀系数Cu';

ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS curvature_coeff_cc NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.curvature_coeff_cc IS '曲率系数Cc';

-- 4. 休止角相关字段
ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS angle_of_repose_dry NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.angle_of_repose_dry IS '休止角(风干)αc (度)';

ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS angle_of_repose_wet NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.angle_of_repose_wet IS '休止角(水下)αm (度)';

-- 5. 土的膨胀特性相关字段
ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS free_swelling_ratio NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.free_swelling_ratio IS '自由膨胀率δef (%)';

-- 6. 渗透系数相关字段
ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS permeability_coeff_50kpa NUMERIC(18,6);
COMMENT ON COLUMN uk_project_soil_test_geo_original.permeability_coeff_50kpa IS '渗透系数(固结荷重50kPa) (10^-7 cm/s)';

-- 7. 模版类型字段（用于导出成果表时选择对应模版）
ALTER TABLE uk_project_soil_test_geo_original ADD COLUMN IF NOT EXISTS template_type INTEGER DEFAULT 1;
COMMENT ON COLUMN uk_project_soil_test_geo_original.template_type IS '数据模版类型：1=模版1(土工成果表模版.xlsx)，2=模版2(土工成果表模版-2.xlsx)';
