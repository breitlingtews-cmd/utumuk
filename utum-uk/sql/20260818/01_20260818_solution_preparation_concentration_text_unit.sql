-- 溶液配制浓度按原始录入文本保存，并增加每条记录的浓度单位。

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'geo_solution_preparation'
          AND column_name = 'prepared_concentration'
          AND data_type = 'numeric'
    ) THEN
        ALTER TABLE geo_solution_preparation
            ALTER COLUMN prepared_concentration TYPE varchar(50)
            USING CASE
                WHEN prepared_concentration IS NULL THEN NULL
                WHEN prepared_concentration::text LIKE '%.%'
                    THEN regexp_replace(regexp_replace(prepared_concentration::text, '0+$', ''), '\.$', '')
                ELSE prepared_concentration::text
            END;
    END IF;

    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'geo_solution_preparation'
          AND column_name = 'standardized_concentration'
          AND data_type = 'numeric'
    ) THEN
        ALTER TABLE geo_solution_preparation
            ALTER COLUMN standardized_concentration TYPE varchar(50)
            USING CASE
                WHEN standardized_concentration IS NULL THEN NULL
                WHEN standardized_concentration::text LIKE '%.%'
                    THEN regexp_replace(regexp_replace(standardized_concentration::text, '0+$', ''), '\.$', '')
                ELSE standardized_concentration::text
            END;
    END IF;
END $$;

ALTER TABLE geo_solution_preparation
    ADD COLUMN IF NOT EXISTS concentration_unit varchar(16);

UPDATE geo_solution_preparation
SET concentration_unit = 'MOL_L'
WHERE concentration_unit IS NULL OR concentration_unit = '';

ALTER TABLE geo_solution_preparation
    ALTER COLUMN concentration_unit SET DEFAULT 'MOL_L',
    ALTER COLUMN concentration_unit SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'ck_solution_preparation_concentration_unit'
          AND conrelid = 'geo_solution_preparation'::regclass
    ) THEN
        ALTER TABLE geo_solution_preparation
            ADD CONSTRAINT ck_solution_preparation_concentration_unit
                CHECK (concentration_unit IN ('MOL_L', 'G_L', 'NONE'));
    END IF;
END $$;

COMMENT ON COLUMN geo_solution_preparation.prepared_concentration IS '配制浓度原始录入文本';
COMMENT ON COLUMN geo_solution_preparation.standardized_concentration IS '标定浓度原始录入文本';
COMMENT ON COLUMN geo_solution_preparation.concentration_unit IS '浓度单位：MOL_L-mol/L，G_L-g/L，NONE-不适用（固体指示剂）';
