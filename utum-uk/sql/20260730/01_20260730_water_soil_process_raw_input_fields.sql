-- 水腐蚀、土易溶盐过程数据约束及土易溶盐含水率原始录入字段

ALTER TABLE geo_soil_soluble_salt_process
    ADD COLUMN IF NOT EXISTS wet_soil_box_weight NUMERIC(20,8),
    ADD COLUMN IF NOT EXISTS dry_soil_box_weight NUMERIC(20,8),
    ADD COLUMN IF NOT EXISTS box_weight NUMERIC(20,8);

COMMENT ON COLUMN geo_soil_soluble_salt_process.wet_soil_box_weight IS '湿土重（含盒），单位g';
COMMENT ON COLUMN geo_soil_soluble_salt_process.dry_soil_box_weight IS '干土重（含盒），单位g';
COMMENT ON COLUMN geo_soil_soluble_salt_process.box_weight IS '盒重，单位g';

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_indexes
        WHERE schemaname = current_schema()
          AND indexname = 'uk_water_corrosion_project_sample_active'
    ) AND NOT EXISTS (
        SELECT 1
        FROM geo_water_corrosion_process
        WHERE del_flag = '0' AND project_id IS NOT NULL AND sample_id IS NOT NULL
        GROUP BY project_id, sample_id
        HAVING COUNT(*) > 1
    ) THEN
        CREATE UNIQUE INDEX uk_water_corrosion_project_sample_active
            ON geo_water_corrosion_process(project_id, sample_id)
            WHERE del_flag = '0';
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_indexes
        WHERE schemaname = current_schema()
          AND indexname = 'uk_soil_salt_project_sample_active'
    ) AND NOT EXISTS (
        SELECT 1
        FROM geo_soil_soluble_salt_process
        WHERE del_flag = '0' AND project_id IS NOT NULL AND sample_id IS NOT NULL
        GROUP BY project_id, sample_id
        HAVING COUNT(*) > 1
    ) THEN
        CREATE UNIQUE INDEX uk_soil_salt_project_sample_active
            ON geo_soil_soluble_salt_process(project_id, sample_id)
            WHERE del_flag = '0';
    END IF;
END $$;
