ALTER TABLE uk_project_rock_point_load_original
    ADD COLUMN IF NOT EXISTS weathering_degree varchar(60);

COMMENT ON COLUMN uk_project_rock_point_load_original.weathering_degree IS '风化程度';
