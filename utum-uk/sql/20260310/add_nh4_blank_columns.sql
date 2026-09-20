-- NH4+ 添加空白V₀初读数和终读数字段
-- 用于支持 NH4+ 项目的空白 V₂ ml 差量计算
ALTER TABLE geo_water_corrosion_process ADD COLUMN nh4_blank_init NUMERIC(20,6);
ALTER TABLE geo_water_corrosion_process ADD COLUMN nh4_blank_final NUMERIC(20,6);

COMMENT ON COLUMN geo_water_corrosion_process.nh4_blank_init IS 'NH4+空白初读数';
COMMENT ON COLUMN geo_water_corrosion_process.nh4_blank_final IS 'NH4+空白终读数';

