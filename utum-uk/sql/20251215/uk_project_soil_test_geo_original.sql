-- ----------------------------
-- Table structure for uk_project_soil_test_geo_original
-- 土工试验数据表 - 原始记录
-- ----------------------------
DROP TABLE IF EXISTS "uk_project_soil_test_geo_original";
CREATE TABLE "uk_project_soil_test_geo_original" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  
  -- 基础信息
  "project_id" varchar(32) COLLATE "pg_catalog"."default",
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
  
  -- 颗粒分析 (Particle Size Analysis)
  "particle_gravel" numeric(10,1), -- 砾粒 >2mm (%)
  "particle_sand_coarse" numeric(10,1), -- 粗砂 0.5-2mm (%)
  "particle_sand_medium" numeric(10,1), -- 中砂 0.25-0.5mm (%)
  "particle_sand_fine" numeric(10,1), -- 细砂 0.075-0.25mm (%)
  "particle_silt" numeric(10,1), -- 粉粒 0.005-0.075mm (%)
  "particle_clay" numeric(10,1), -- 粘粒 <0.005mm (%)
  
  -- 化学分析 (Chemical Analysis)
  "organic_content" numeric(10,2), -- 有机质含量 (%)
  "ph_value" numeric(4,2), -- pH值
  
  -- 工程分类与描述
  "soil_classification" varchar(100) COLLATE "pg_catalog"."default", -- 土样分类与定名
  "soil_state" varchar(50) COLLATE "pg_catalog"."default", -- 状态或密度
  "soil_color" varchar(50) COLLATE "pg_catalog"."default", -- 土样颜色
  "soil_description" text COLLATE "pg_catalog"."default", -- 土样描述说明
  
  -- 审计字段
  "creator" varchar(64) COLLATE "pg_catalog"."default", -- 创建者
  "create_time" timestamp(6) DEFAULT CURRENT_TIMESTAMP, -- 创建时间
  "update_time" timestamp(6) DEFAULT CURRENT_TIMESTAMP, -- 更新时间
  
  CONSTRAINT "pk_uk_project_soil_test_geo_original" PRIMARY KEY ("id")
);

-- Add comments
COMMENT ON TABLE "uk_project_soil_test_geo_original" IS '土工试验数据表-原始记录';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."id" IS '主键ID (32位UUID)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."project_id" IS '项目ID';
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
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."particle_gravel" IS '砾粒 >2mm (%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."particle_sand_coarse" IS '粗砂 0.5-2mm (%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."particle_sand_medium" IS '中砂 0.25-0.5mm (%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."particle_sand_fine" IS '细砂 0.075-0.25mm (%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."particle_silt" IS '粉粒 0.005-0.075mm (%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."particle_clay" IS '粘粒 <0.005mm (%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."organic_content" IS '有机质含量(%)';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."ph_value" IS 'pH值';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."soil_classification" IS '土样分类与定名';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."soil_state" IS '状态或密度';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."soil_color" IS '土样颜色';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."soil_description" IS '土样描述说明';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."creator" IS '创建者';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."create_time" IS '创建时间';
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."update_time" IS '更新时间';
