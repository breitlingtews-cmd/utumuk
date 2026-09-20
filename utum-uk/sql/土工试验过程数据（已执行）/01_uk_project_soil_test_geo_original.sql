-- =====================================================
-- 土工试验数据表 - 原始记录 (完整版)
-- 表名: uk_project_soil_test_geo_original
-- 整合来源: 20251215、20260129(add_entrust_id)、20260130(add_fields)
-- 整合时间: 2026-02-12
-- =====================================================

DROP TABLE IF EXISTS "uk_project_soil_test_geo_original";
CREATE TABLE "uk_project_soil_test_geo_original" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  
  -- 基础信息
  "project_id" varchar(32) COLLATE "pg_catalog"."default",
  "entrust_id" varchar(64) COLLATE "pg_catalog"."default", -- 关联委托ID (20260129新增)
  "lab_no" varchar(50) COLLATE "pg_catalog"."default", -- 室内编号
  "sample_no" varchar(50) COLLATE "pg_catalog"."default", -- 土样编号
  "layer_no" varchar(50) COLLATE "pg_catalog"."default", -- 土层编号
  "drill_hole_no" varchar(50) COLLATE "pg_catalog"."default", -- 钻孔编号
  "depth" varchar(50) COLLATE "pg_catalog"."default", -- 取土深度 (m), 支持范围值如 "11.3-11.5"
  
  -- 物理性质 (Physical Properties)
  "water_content" numeric(10,1), -- 含水率 w (%)
  "specific_gravity" numeric(10,2), -- 土粒比重 Gs
  "natural_density" numeric(10,2), -- 天然密度/湿密度 ρ (g/cm3)
  "dry_density" numeric(10,2), -- 干密度 ρd (g/cm3)
  "saturation" numeric(10,1), -- 饱和度 Sr (%)
  "void_ratio" numeric(10,3), -- 孔隙比 e
  
  -- 界限含水率 (Atterberg Limits)
  "liquid_limit" numeric(10,1), -- 液限 wL (%)
  "plastic_limit" numeric(10,1), -- 塑限 wP (%)
  "plasticity_index" numeric(10,1), -- 塑性指数 Ip
  "liquidity_index" numeric(10,2), -- 液性指数 IL
  
  -- 剪切试验 (Shear Test)
  "shear_method" varchar(50) COLLATE "pg_catalog"."default", -- 试验方法 (快剪/固快等)
  "cohesion_c" numeric(10,1), -- 凝聚力 C (kPa)
  "internal_friction_angle" numeric(10,1), -- 内摩擦角 φ (度)
  
  -- 压缩试验 (Compression Test)
  "compression_modulus_es12" numeric(10,2), -- 压缩模量 Es1-2 (MPa)
  "compressibility_coeff_a12" numeric(10,3), -- 压缩系数 a1-2 (MPa-1)
  
  -- 压缩试验 - 高压固结 (High Pressure Consolidation)
  "pre_consolidation_pressure" numeric(10,1), -- 先期固结压力 Pc (kPa)
  "compression_index_cc" numeric(10,3), -- 压缩指数 Cc
  "swelling_index_cs" numeric(10,3), -- 回弹指数 Cs
  
  -- 固结系数 (20260130新增)
  "cv100" numeric(18,6), -- 固结系数(固结荷重100kPa) (时间平方/min)
  "cv200" numeric(18,6), -- 固结系数(固结荷重200kPa) (时间平方/min)
  
  -- 三轴(UU)试验 (20260130新增)
  "triaxial_uu_cohesion_cu" numeric(18,6), -- 三轴UU凝聚力Cu (kPa)
  "triaxial_uu_friction_angle" numeric(18,6), -- 三轴UU内摩擦角Φu (度)
  
  -- 无侧限压缩试验 (20260130新增)
  "unconfined_strength_undisturbed" numeric(18,6), -- 无侧限抗压强度(原状)qu (kPa)
  "unconfined_strength_remolded" numeric(18,6), -- 无侧限抗压强度(重塑)qu' (kPa)
  "sensitivity_st" numeric(18,6), -- 灵敏度St
  
  -- 颗粒分析 (Particle Size Analysis)
  "particle_gravel" numeric(10,1), -- 砾粒 >2mm (%)
  "particle_sand_coarse" numeric(10,1), -- 粗砂 0.5-2mm (%)
  "particle_sand_medium" numeric(10,1), -- 中砂 0.25-0.5mm (%)
  "particle_sand_fine" numeric(10,1), -- 细砂 0.075-0.25mm (%)
  "particle_silt" numeric(10,1), -- 粉粒 0.005-0.075mm (%)
  "particle_clay" numeric(10,1), -- 粘粒 <0.005mm (%)
  
  -- 界限粒径 (20260130新增)
  "effective_diameter_d10" numeric(18,6), -- 有效粒径d10 (mm)
  "average_diameter_d50" numeric(18,6), -- 平均粒径d50 (mm)
  "limiting_diameter_d60" numeric(18,6), -- 限制粒径d60 (mm)
  "uniformity_coeff_cu" numeric(18,6), -- 不均匀系数Cu
  "curvature_coeff_cc" numeric(18,6), -- 曲率系数Cc
  
  -- 休止角 (20260130新增)
  "angle_of_repose_dry" numeric(18,6), -- 休止角(风干)αc (度)
  "angle_of_repose_wet" numeric(18,6), -- 休止角(水下)αm (度)
  
  -- 土的膨胀特性 (20260130新增)
  "free_swelling_ratio" numeric(18,6), -- 自由膨胀率δef (%)
  
  -- 渗透系数 (20260130新增)
  "permeability_coeff_50kpa" numeric(18,6), -- 渗透系数(固结荷重50kPa) (10^-7 cm/s)
  
  -- 化学分析 (Chemical Analysis)
  "organic_content" numeric(10,2), -- 有机质含量 (%)
  "ph_value" numeric(4,2), -- pH值
  
  -- 工程分类与描述
  "soil_classification" varchar(100) COLLATE "pg_catalog"."default", -- 土样分类与定名
  "soil_state" varchar(50) COLLATE "pg_catalog"."default", -- 状态或密度
  "soil_color" varchar(50) COLLATE "pg_catalog"."default", -- 土样颜色
  "soil_description" text COLLATE "pg_catalog"."default", -- 土样描述说明
  
  -- 模版类型 (20260130新增)
  "template_type" integer DEFAULT 1, -- 数据模版类型：1=模版1(土工成果表模版.xlsx)，2=模版2(土工成果表模版-2.xlsx)
  
  -- 审计字段
  "creator" varchar(64) COLLATE "pg_catalog"."default", -- 创建者
  "create_time" timestamp(6) DEFAULT CURRENT_TIMESTAMP, -- 创建时间
  "update_time" timestamp(6) DEFAULT CURRENT_TIMESTAMP, -- 更新时间
  
  CONSTRAINT "pk_uk_project_soil_test_geo_original" PRIMARY KEY ("id")
);

-- 添加表注释
COMMENT ON TABLE "uk_project_soil_test_geo_original" IS '土工试验数据表-原始记录';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."id" IS '主键ID (32位UUID)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."project_id" IS '项目ID';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."entrust_id" IS '关联委托ID';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."lab_no" IS '室内编号';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."sample_no" IS '土样编号';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."layer_no" IS '土层编号';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."drill_hole_no" IS '钻孔编号';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."depth" IS '取土深度(m) - 可存储范围值';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."water_content" IS '含水率(%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."specific_gravity" IS '土粒比重 Gs';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."natural_density" IS '湿密度(g/cm3)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."dry_density" IS '干密度(g/cm3)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."saturation" IS '饱和度(%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."void_ratio" IS '孔隙比';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."liquid_limit" IS '液限(%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."plastic_limit" IS '塑限(%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."plasticity_index" IS '塑性指数';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."liquidity_index" IS '液性指数';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."shear_method" IS '剪切试验方法';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."cohesion_c" IS '凝聚力(kPa)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."internal_friction_angle" IS '内摩擦角(度)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."compression_modulus_es12" IS '压缩模量 Es1-2(MPa)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."compressibility_coeff_a12" IS '压缩系数 a1-2(MPa-1)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."pre_consolidation_pressure" IS '先期固结压力 Pc(kPa)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."compression_index_cc" IS '压缩指数Cc';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."swelling_index_cs" IS '回弹指数Cs';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."cv100" IS '固结系数(固结荷重100kPa) (时间平方/min)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."cv200" IS '固结系数(固结荷重200kPa) (时间平方/min)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."triaxial_uu_cohesion_cu" IS '三轴UU凝聚力Cu (kPa)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."triaxial_uu_friction_angle" IS '三轴UU内摩擦角Φu (度)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."unconfined_strength_undisturbed" IS '无侧限抗压强度(原状)qu (kPa)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."unconfined_strength_remolded" IS '无侧限抗压强度(重塑)qu'' (kPa)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."sensitivity_st" IS '灵敏度St';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."particle_gravel" IS '砾粒 >2mm (%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."particle_sand_coarse" IS '粗砂 0.5-2mm (%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."particle_sand_medium" IS '中砂 0.25-0.5mm (%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."particle_sand_fine" IS '细砂 0.075-0.25mm (%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."particle_silt" IS '粉粒 0.005-0.075mm (%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."particle_clay" IS '粘粒 <0.005mm (%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."effective_diameter_d10" IS '有效粒径d10 (mm)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."average_diameter_d50" IS '平均粒径d50 (mm)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."limiting_diameter_d60" IS '限制粒径d60 (mm)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."uniformity_coeff_cu" IS '不均匀系数Cu';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."curvature_coeff_cc" IS '曲率系数Cc';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."angle_of_repose_dry" IS '休止角(风干)αc (度)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."angle_of_repose_wet" IS '休止角(水下)αm (度)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."free_swelling_ratio" IS '自由膨胀率δef (%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."permeability_coeff_50kpa" IS '渗透系数(固结荷重50kPa) (10^-7 cm/s)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."organic_content" IS '有机质含量(%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."ph_value" IS 'pH值';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."soil_classification" IS '土样分类与定名';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."soil_state" IS '状态或密度';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."soil_color" IS '土样颜色';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."soil_description" IS '土样描述说明';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."template_type" IS '数据模版类型：1=模版1(土工成果表模版.xlsx)，2=模版2(土工成果表模版-2.xlsx)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."creator" IS '创建者';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."create_time" IS '创建时间';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."update_time" IS '更新时间';

-- 创建索引
CREATE INDEX "idx_soil_test_geo_project_id" ON "uk_project_soil_test_geo_original" ("project_id");
CREATE INDEX "idx_soil_test_geo_entrust_id" ON "uk_project_soil_test_geo_original" ("entrust_id");
