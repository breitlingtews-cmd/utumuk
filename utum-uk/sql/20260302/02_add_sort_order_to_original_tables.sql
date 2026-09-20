-- =====================================================
-- 过程数据三张原始记录表新增 sort_order 字段
-- 用途：保持导入时的原表行顺序，生成成果审批时与导入顺序一致
-- 日期: 2026-03-02
-- =====================================================

-- 1. 土工试验原始记录表
ALTER TABLE uk_project_soil_test_geo_original
    ADD COLUMN IF NOT EXISTS "sort_order" integer;

COMMENT ON COLUMN "uk_project_soil_test_geo_original"."sort_order" IS '排序序号（原表行号，用于保持导入顺序）';


-- 2. 岩石单轴抗压试验原始记录表
ALTER TABLE uk_project_rock_uniaxial_original
    ADD COLUMN IF NOT EXISTS "sort_order" integer;

COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."sort_order" IS '排序序号（原表行号，用于保持导入顺序）';


-- 3. 岩石点载荷试验原始记录表
ALTER TABLE uk_project_rock_point_load_original
    ADD COLUMN IF NOT EXISTS "sort_order" integer;

COMMENT ON COLUMN "uk_project_rock_point_load_original"."sort_order" IS '排序序号（原表行号，用于保持导入顺序）';
