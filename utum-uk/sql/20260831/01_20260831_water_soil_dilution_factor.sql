-- 水腐蚀性、土易溶盐过程数据增加按项目设置的样品稀释倍数。
-- PH不参与摩尔含量计算，不设置稀释倍数；历史数据统一按1倍处理。

ALTER TABLE geo_water_corrosion_process
    ADD COLUMN IF NOT EXISTS hco3_phenol_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS hco3_methyl_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS co2_free_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS cl_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS total_alkali_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS ca_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS mg_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS so4_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS co2_corr_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS nh4_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS oh_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS co3_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1;

ALTER TABLE geo_soil_soluble_salt_process
    ADD COLUMN IF NOT EXISTS hco3_phenol_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS hco3_methyl_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS cl_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS total_alkali_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS ca_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS mg_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS so4_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS co3_dilution_factor numeric(12, 4) NOT NULL DEFAULT 1;

COMMENT ON COLUMN geo_water_corrosion_process.hco3_phenol_dilution_factor IS 'HCO3-酚酞样品稀释倍数';
COMMENT ON COLUMN geo_water_corrosion_process.hco3_methyl_dilution_factor IS 'HCO3-甲基橙样品稀释倍数';
COMMENT ON COLUMN geo_water_corrosion_process.co2_free_dilution_factor IS '游离CO2样品稀释倍数';
COMMENT ON COLUMN geo_water_corrosion_process.cl_dilution_factor IS 'Cl-样品稀释倍数';
COMMENT ON COLUMN geo_water_corrosion_process.total_alkali_dilution_factor IS '总硬样品稀释倍数';
COMMENT ON COLUMN geo_water_corrosion_process.ca_dilution_factor IS 'Ca2+样品稀释倍数';
COMMENT ON COLUMN geo_water_corrosion_process.mg_dilution_factor IS 'Mg2+样品稀释倍数';
COMMENT ON COLUMN geo_water_corrosion_process.so4_dilution_factor IS 'SO42-样品稀释倍数';
COMMENT ON COLUMN geo_water_corrosion_process.co2_corr_dilution_factor IS '侵蚀性CO2样品稀释倍数';
COMMENT ON COLUMN geo_water_corrosion_process.nh4_dilution_factor IS 'NH4+样品稀释倍数';
COMMENT ON COLUMN geo_water_corrosion_process.oh_dilution_factor IS 'OH-样品稀释倍数';
COMMENT ON COLUMN geo_water_corrosion_process.co3_dilution_factor IS 'CO32-样品稀释倍数';

COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_phenol_dilution_factor IS 'HCO3-酚酞样品稀释倍数';
COMMENT ON COLUMN geo_soil_soluble_salt_process.hco3_methyl_dilution_factor IS 'HCO3-甲基橙样品稀释倍数';
COMMENT ON COLUMN geo_soil_soluble_salt_process.cl_dilution_factor IS 'Cl-样品稀释倍数';
COMMENT ON COLUMN geo_soil_soluble_salt_process.total_alkali_dilution_factor IS '总硬样品稀释倍数';
COMMENT ON COLUMN geo_soil_soluble_salt_process.ca_dilution_factor IS 'Ca2+样品稀释倍数';
COMMENT ON COLUMN geo_soil_soluble_salt_process.mg_dilution_factor IS 'Mg2+样品稀释倍数';
COMMENT ON COLUMN geo_soil_soluble_salt_process.so4_dilution_factor IS 'SO42-样品稀释倍数';
COMMENT ON COLUMN geo_soil_soluble_salt_process.co3_dilution_factor IS 'CO32-样品稀释倍数';

ALTER TABLE geo_water_corrosion_process
    DROP CONSTRAINT IF EXISTS chk_water_corrosion_dilution_factor,
    ADD CONSTRAINT chk_water_corrosion_dilution_factor CHECK (
        hco3_phenol_dilution_factor > 0 AND hco3_methyl_dilution_factor > 0
        AND co2_free_dilution_factor > 0 AND cl_dilution_factor > 0
        AND total_alkali_dilution_factor > 0 AND ca_dilution_factor > 0
        AND mg_dilution_factor > 0 AND so4_dilution_factor > 0
        AND co2_corr_dilution_factor > 0 AND nh4_dilution_factor > 0
        AND oh_dilution_factor > 0 AND co3_dilution_factor > 0
    );

ALTER TABLE geo_soil_soluble_salt_process
    DROP CONSTRAINT IF EXISTS chk_soil_salt_dilution_factor,
    ADD CONSTRAINT chk_soil_salt_dilution_factor CHECK (
        hco3_phenol_dilution_factor > 0 AND hco3_methyl_dilution_factor > 0
        AND cl_dilution_factor > 0 AND total_alkali_dilution_factor > 0
        AND ca_dilution_factor > 0 AND mg_dilution_factor > 0
        AND so4_dilution_factor > 0 AND co3_dilution_factor > 0
    );
