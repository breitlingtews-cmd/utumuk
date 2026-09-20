-- 为过程数据表添加委托ID字段
-- 执行时间：2026-01-29

-- 1. 土工试验过程数据表添加委托ID字段
ALTER TABLE "uk_project_soil_test_geo_original" ADD COLUMN IF NOT EXISTS "entrust_id" VARCHAR(64);
COMMENT ON COLUMN "uk_project_soil_test_geo_original"."entrust_id" IS '关联委托ID';
CREATE INDEX IF NOT EXISTS "idx_soil_test_geo_entrust_id" ON "uk_project_soil_test_geo_original" ("entrust_id");

-- 2. 岩石单轴抗压试验过程数据表添加委托ID字段
ALTER TABLE "uk_project_rock_uniaxial_original" ADD COLUMN IF NOT EXISTS "entrust_id" VARCHAR(64);
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."entrust_id" IS '关联委托ID';
CREATE INDEX IF NOT EXISTS "idx_rock_uniaxial_entrust_id" ON "uk_project_rock_uniaxial_original" ("entrust_id");

-- 3. 岩石点载荷试验过程数据表添加委托ID字段
ALTER TABLE "uk_project_rock_point_load_original" ADD COLUMN IF NOT EXISTS "entrust_id" VARCHAR(64);
COMMENT ON COLUMN "uk_project_rock_point_load_original"."entrust_id" IS '关联委托ID';
CREATE INDEX IF NOT EXISTS "idx_rock_point_load_entrust_id" ON "uk_project_rock_point_load_original" ("entrust_id");
