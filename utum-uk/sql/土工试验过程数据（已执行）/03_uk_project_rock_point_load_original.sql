-- =====================================================
-- 岩石点载荷试验数据表 - 原始记录 (完整版)
-- 表名: uk_project_rock_point_load_original
-- 整合来源: 20251216、20260129(add_entrust_id)
-- 整合时间: 2026-02-12
-- =====================================================

DROP TABLE IF EXISTS "uk_project_rock_point_load_original";
CREATE TABLE "uk_project_rock_point_load_original" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  
  -- 基础信息
  "project_id" varchar(32) COLLATE "pg_catalog"."default", -- 项目ID
  "entrust_id" varchar(64) COLLATE "pg_catalog"."default", -- 关联委托ID (20260129新增)
  "sample_no" varchar(50) COLLATE "pg_catalog"."default", -- 试样编号
  "drill_hole_no" varchar(100) COLLATE "pg_catalog"."default", -- 钻孔编号
  "sample_depth" varchar(50) COLLATE "pg_catalog"."default", -- 取样深度 (m)
  "field_name" varchar(100) COLLATE "pg_catalog"."default", -- 野外定名 (岩性)
  "rock_color" varchar(50) COLLATE "pg_catalog"."default", -- 岩石颜色
  
  -- 试验条件
  "test_type" varchar(50) COLLATE "pg_catalog"."default", -- 试验类别(轴向、径向、不规则)
  "test_state" varchar(50) COLLATE "pg_catalog"."default", -- 试验状态
  
  -- 试样尺寸与质量
  "failure_height" numeric(10,2), -- 破坏面高度 (mm)
  "failure_width" numeric(10,2), -- 破坏面宽度 (mm)
  "mass" numeric(10,2), -- 质量 (g)
  "de" numeric(10,2), -- De (mm) 等效直径
  
  -- 试验结果
  "failure_load" numeric(10,2), -- 破坏荷载 P (kN)
  "uncorrected_strength" numeric(10,2), -- 未修正点荷载强度 IS (MPa)
  "point_load_index" numeric(10,2), -- 点荷载强度指数 IS(50) (MPa)
  "anisotropy_index" numeric(10,3), -- 各向异性指数 Ia(50)
  
  -- 备注(单轴抗压强度)
  "uniaxial_strength" numeric(10,2), -- 单轴抗压强度换算值 (MPa)
  "remark" text COLLATE "pg_catalog"."default", -- 备注
  
  -- 审计字段
  "creator" varchar(64) COLLATE "pg_catalog"."default", -- 创建者
  "create_time" timestamp(6) DEFAULT CURRENT_TIMESTAMP, -- 创建时间
  "update_time" timestamp(6) DEFAULT CURRENT_TIMESTAMP, -- 更新时间
  
  CONSTRAINT "pk_uk_project_rock_point_load_original" PRIMARY KEY ("id")
);

-- 添加表注释
COMMENT ON TABLE "uk_project_rock_point_load_original" IS '岩石点载荷试验数据表-原始记录';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."id" IS '主键ID (32位UUID)';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."project_id" IS '项目ID';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."entrust_id" IS '关联委托ID';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."sample_no" IS '试样编号';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."drill_hole_no" IS '钻孔编号';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."sample_depth" IS '取样深度(m)';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."field_name" IS '野外定名(岩性)';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."rock_color" IS '岩石颜色';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."test_type" IS '试验类别(轴向、径向、不规则)';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."test_state" IS '试验状态';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."failure_height" IS '破坏面高度(mm)';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."failure_width" IS '破坏面宽度(mm)';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."mass" IS '质量(g)';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."de" IS 'De等效直径(mm)';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."failure_load" IS '破坏荷载P(kN)';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."uncorrected_strength" IS '未修正点荷载强度IS(MPa)';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."point_load_index" IS '点荷载强度指数IS(50)(MPa)';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."anisotropy_index" IS '各向异性指数Ia(50)';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."uniaxial_strength" IS '单轴抗压强度换算值(MPa)';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."remark" IS '备注';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."creator" IS '创建者';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."create_time" IS '创建时间';
COMMENT ON COLUMN "uk_project_rock_point_load_original"."update_time" IS '更新时间';

-- 创建索引
CREATE INDEX "idx_rock_point_load_project_id" ON "uk_project_rock_point_load_original" ("project_id");
CREATE INDEX "idx_rock_point_load_entrust_id" ON "uk_project_rock_point_load_original" ("entrust_id");
CREATE INDEX "idx_rock_point_load_sample_no" ON "uk_project_rock_point_load_original" ("sample_no");
CREATE INDEX "idx_rock_point_load_drill_hole_no" ON "uk_project_rock_point_load_original" ("drill_hole_no");
