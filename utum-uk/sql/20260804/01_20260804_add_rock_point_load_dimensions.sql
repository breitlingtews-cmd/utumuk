-- 岩石点荷载原始记录增加加载方向尺寸字段
ALTER TABLE uk_project_rock_point_load_original
    ADD COLUMN IF NOT EXISTS loading_point_height numeric(20,8),
    ADD COLUMN IF NOT EXISTS sample_length numeric(20,8),
    ADD COLUMN IF NOT EXISTS sample_width numeric(20,8);

COMMENT ON COLUMN uk_project_rock_point_load_original.loading_point_height IS '加载点高度(mm)';
COMMENT ON COLUMN uk_project_rock_point_load_original.sample_length IS '试样长(mm)';
COMMENT ON COLUMN uk_project_rock_point_load_original.sample_width IS '试样宽(mm)';
