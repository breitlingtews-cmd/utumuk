-- =====================================================
-- 岩石单轴抗压试验数据表 - 原始记录 (完整版)
-- 表名: uk_project_rock_uniaxial_original
-- 整合来源: 20251216、20260129(add_entrust_id)
-- 整合时间: 2026-02-12
-- =====================================================

DROP TABLE IF EXISTS "uk_project_rock_uniaxial_original";
CREATE TABLE "uk_project_rock_uniaxial_original" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  
  -- 基础信息
  "project_id" varchar(32) COLLATE "pg_catalog"."default", -- 项目ID
  "entrust_id" varchar(64) COLLATE "pg_catalog"."default", -- 关联委托ID (20260129新增)
  "sample_no" varchar(50) COLLATE "pg_catalog"."default", -- 试样编号
  "field_no" varchar(100) COLLATE "pg_catalog"."default", -- 野外编号
  "sample_depth" varchar(50) COLLATE "pg_catalog"."default", -- 取样深度 (m)
  "field_name" varchar(100) COLLATE "pg_catalog"."default", -- 野外定名 (岩性)
  "rock_color" varchar(50) COLLATE "pg_catalog"."default", -- 岩石颜色
  
  -- 质量测量 (3组)
  "mass_1" numeric(10,2), -- 质量1 (g)
  "mass_2" numeric(10,2), -- 质量2 (g)
  "mass_3" numeric(10,2), -- 质量3 (g)
  
  -- 高度测量 (3组)
  "height_1" numeric(10,2), -- 高1 (mm)
  "height_2" numeric(10,2), -- 高2 (mm)
  "height_3" numeric(10,2), -- 高3 (mm)
  
  -- 直径测量 (3组)
  "diameter_1" numeric(10,2), -- 直径1 (mm)
  "diameter_2" numeric(10,2), -- 直径2 (mm)
  "diameter_3" numeric(10,2), -- 直径3 (mm)
  
  -- 密度 (天然/烘干/饱和)
  "natural_density" numeric(10,3), -- 天然密度 (g/cm³)
  "dried_density" numeric(10,3), -- 烘干密度 (g/cm³)
  "saturated_density" numeric(10,3), -- 饱和密度 (g/cm³)
  
  -- 高径比
  "height_diameter_ratio_1" numeric(10,2), -- 高径比1
  "height_diameter_ratio_2" numeric(10,2), -- 高径比2
  "height_diameter_ratio_3" numeric(10,2), -- 高径比3
  
  -- 极限荷载 (3组)
  "failure_load_1" numeric(10,2), -- 极限荷载1 (kN)
  "failure_load_2" numeric(10,2), -- 极限荷载2 (kN)
  "failure_load_3" numeric(10,2), -- 极限荷载3 (kN)
  
  -- 天然抗压强度
  "natural_strength_1" numeric(10,2), -- 天然抗压强度1 (MPa)
  "natural_strength_2" numeric(10,2), -- 天然抗压强度2 (MPa)
  "natural_strength_3" numeric(10,2), -- 天然抗压强度3 (MPa)
  "natural_converted_strength_1" numeric(10,2), -- 天然换算后单轴抗压强度1 (MPa)
  "natural_converted_strength_2" numeric(10,2), -- 天然换算后单轴抗压强度2 (MPa)
  "natural_converted_strength_3" numeric(10,2), -- 天然换算后单轴抗压强度3 (MPa)
  "natural_avg_strength" numeric(10,2), -- 天然平均强度 (MPa)
  
  -- 风干抗压强度
  "dried_strength_1" numeric(10,2), -- 风干抗压强度1 (MPa)
  "dried_strength_2" numeric(10,2), -- 风干抗压强度2 (MPa)
  "dried_strength_3" numeric(10,2), -- 风干抗压强度3 (MPa)
  "dried_converted_strength_1" numeric(10,2), -- 风干换算后单轴抗压强度1 (MPa)
  "dried_converted_strength_2" numeric(10,2), -- 风干换算后单轴抗压强度2 (MPa)
  "dried_converted_strength_3" numeric(10,2), -- 风干换算后单轴抗压强度3 (MPa)
  "dried_avg_strength" numeric(10,2), -- 风干平均强度 (MPa)
  
  -- 饱和抗压强度
  "saturated_strength_1" numeric(10,2), -- 饱和抗压强度1 (MPa)
  "saturated_strength_2" numeric(10,2), -- 饱和抗压强度2 (MPa)
  "saturated_strength_3" numeric(10,2), -- 饱和抗压强度3 (MPa)
  "saturated_converted_strength_1" numeric(10,2), -- 饱和换算后单轴抗压强度1 (MPa)
  "saturated_converted_strength_2" numeric(10,2), -- 饱和换算后单轴抗压强度2 (MPa)
  "saturated_converted_strength_3" numeric(10,2), -- 饱和换算后单轴抗压强度3 (MPa)
  "saturated_avg_strength" numeric(10,2), -- 饱和平均强度 (MPa)
  
  -- 备注
  "remark" text COLLATE "pg_catalog"."default", -- 备注
  
  -- 审计字段
  "creator" varchar(64) COLLATE "pg_catalog"."default", -- 创建者
  "create_time" timestamp(6) DEFAULT CURRENT_TIMESTAMP, -- 创建时间
  "update_time" timestamp(6) DEFAULT CURRENT_TIMESTAMP, -- 更新时间
  
  CONSTRAINT "pk_uk_project_rock_uniaxial_original" PRIMARY KEY ("id")
);

-- 添加表注释
COMMENT ON TABLE "uk_project_rock_uniaxial_original" IS '岩石单轴抗压试验数据表-原始记录';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."id" IS '主键ID (32位UUID)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."project_id" IS '项目ID';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."entrust_id" IS '关联委托ID';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."sample_no" IS '试样编号';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."field_no" IS '野外编号';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."sample_depth" IS '取样深度(m)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."field_name" IS '野外定名(岩性)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."rock_color" IS '岩石颜色';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."mass_1" IS '质量1(g)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."mass_2" IS '质量2(g)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."mass_3" IS '质量3(g)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."height_1" IS '高1(mm)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."height_2" IS '高2(mm)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."height_3" IS '高3(mm)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."diameter_1" IS '直径1(mm)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."diameter_2" IS '直径2(mm)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."diameter_3" IS '直径3(mm)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."natural_density" IS '天然密度(g/cm³)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."dried_density" IS '烘干密度(g/cm³)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."saturated_density" IS '饱和密度(g/cm³)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."height_diameter_ratio_1" IS '高径比1';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."height_diameter_ratio_2" IS '高径比2';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."height_diameter_ratio_3" IS '高径比3';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."failure_load_1" IS '极限荷载1(kN)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."failure_load_2" IS '极限荷载2(kN)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."failure_load_3" IS '极限荷载3(kN)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."natural_strength_1" IS '天然抗压强度1(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."natural_strength_2" IS '天然抗压强度2(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."natural_strength_3" IS '天然抗压强度3(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."natural_converted_strength_1" IS '天然换算后单轴抗压强度1(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."natural_converted_strength_2" IS '天然换算后单轴抗压强度2(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."natural_converted_strength_3" IS '天然换算后单轴抗压强度3(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."natural_avg_strength" IS '天然平均强度(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."dried_strength_1" IS '风干抗压强度1(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."dried_strength_2" IS '风干抗压强度2(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."dried_strength_3" IS '风干抗压强度3(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."dried_converted_strength_1" IS '风干换算后单轴抗压强度1(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."dried_converted_strength_2" IS '风干换算后单轴抗压强度2(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."dried_converted_strength_3" IS '风干换算后单轴抗压强度3(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."dried_avg_strength" IS '风干平均强度(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."saturated_strength_1" IS '饱和抗压强度1(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."saturated_strength_2" IS '饱和抗压强度2(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."saturated_strength_3" IS '饱和抗压强度3(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."saturated_converted_strength_1" IS '饱和换算后单轴抗压强度1(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."saturated_converted_strength_2" IS '饱和换算后单轴抗压强度2(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."saturated_converted_strength_3" IS '饱和换算后单轴抗压强度3(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."saturated_avg_strength" IS '饱和平均强度(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."remark" IS '备注';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."creator" IS '创建者';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."create_time" IS '创建时间';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."update_time" IS '更新时间';

-- 创建索引
CREATE INDEX "idx_rock_uniaxial_project_id" ON "uk_project_rock_uniaxial_original" ("project_id");
CREATE INDEX "idx_rock_uniaxial_entrust_id" ON "uk_project_rock_uniaxial_original" ("entrust_id");
CREATE INDEX "idx_rock_uniaxial_sample_no" ON "uk_project_rock_uniaxial_original" ("sample_no");
CREATE INDEX "idx_rock_uniaxial_field_no" ON "uk_project_rock_uniaxial_original" ("field_no");
