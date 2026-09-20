-- 土工试验原始数据：渗透系数需要支持小数点后10位
-- 示例 0.000000041 在 numeric(18,6) 下会被保存为 0.000000

ALTER TABLE uk_project_soil_test_geo_original
    ALTER COLUMN permeability_coeff_50kpa TYPE numeric(20,10);

COMMENT ON COLUMN uk_project_soil_test_geo_original.permeability_coeff_50kpa
    IS '渗透系数(固结荷重50kPa) (10^-7 cm/s)';
