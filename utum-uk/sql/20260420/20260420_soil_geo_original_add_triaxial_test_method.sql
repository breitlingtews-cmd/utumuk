-- ----------------------------
-- 土工试验原始记录表新增三轴试验方法字段
-- 创建时间: 2026-04-20
-- ----------------------------

ALTER TABLE uk_project_soil_test_geo_original
    ADD COLUMN IF NOT EXISTS triaxial_test_method VARCHAR(20);

COMMENT ON COLUMN uk_project_soil_test_geo_original.triaxial_test_method
    IS '三轴试验方法：UU不固结不排水、CU固结不排水、CD固结排水';
