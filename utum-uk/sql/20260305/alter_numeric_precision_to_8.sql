-- ============================================================
-- 修改5张表所有 numeric/decimal 类型字段的小数位为8位
-- 日期: 2026-03-05
-- 说明: 统一将 numeric(10,1)/numeric(10,2)/numeric(10,3)/
--       DECIMAL(10,4)/DECIMAL(10,5) 等类型修改为 numeric(20,8)
-- ============================================================

-- ============================================================
-- 1. geo_soil_soluble_salt_process (土的易溶盐试验过程数据表)
-- 原类型: DECIMAL(10,4) / DECIMAL(10,5)
-- ============================================================
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN water_content TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN ph_temperature TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN ph_value TYPE numeric(20,8);
-- HCO3酚酞
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_phenol_init_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_phenol_final_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_phenol_init_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_phenol_final_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_phenol_blank_init TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_phenol_blank_final TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_phenol_molar TYPE numeric(20,8);
-- HCO3甲基橙
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_methyl_init_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_methyl_final_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_methyl_init_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_methyl_final_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_methyl_blank_init TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_methyl_blank_final TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN hco3_methyl_molar TYPE numeric(20,8);
-- CO2游离
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN co2_free_init_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN co2_free_final_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN co2_free_init_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN co2_free_final_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN co2_free_blank_init TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN co2_free_blank_final TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN co2_free_molar TYPE numeric(20,8);
-- Cl-氯离子
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN cl_init_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN cl_final_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN cl_init_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN cl_final_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN cl_blank_init TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN cl_blank_final TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN cl_molar TYPE numeric(20,8);
-- 1/2总碱
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN total_alkali_init_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN total_alkali_final_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN total_alkali_init_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN total_alkali_final_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN total_alkali_blank_init TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN total_alkali_blank_final TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN total_alkali_molar TYPE numeric(20,8);
-- 1/2Ca2+ 钙离子
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN ca_init_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN ca_final_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN ca_init_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN ca_final_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN ca_blank_init TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN ca_blank_final TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN ca_molar TYPE numeric(20,8);
-- 1/2SO42- 硫酸根
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN so4_init_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN so4_final_a TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN so4_init_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN so4_final_b TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN so4_blank_init TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN so4_blank_final TYPE numeric(20,8);
ALTER TABLE geo_soil_soluble_salt_process ALTER COLUMN so4_molar TYPE numeric(20,8);


-- ============================================================
-- 2. geo_water_corrosion_process (水腐蚀性试验过程数据表)
-- 原类型: DECIMAL(10,4) / DECIMAL(10,5)
-- ============================================================
ALTER TABLE geo_water_corrosion_process ALTER COLUMN ph_temperature TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN ph_value TYPE numeric(20,8);
-- HCO3酚酞
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_phenol_init_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_phenol_final_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_phenol_init_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_phenol_final_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_phenol_blank_init TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_phenol_blank_final TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_phenol_molar TYPE numeric(20,8);
-- HCO3甲基橙
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_methyl_init_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_methyl_final_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_methyl_init_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_methyl_final_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_methyl_blank_init TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_methyl_blank_final TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN hco3_methyl_molar TYPE numeric(20,8);
-- CO2游离
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_free_init_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_free_final_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_free_init_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_free_final_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_free_blank_init TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_free_blank_final TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_free_molar TYPE numeric(20,8);
-- Cl-氯离子
ALTER TABLE geo_water_corrosion_process ALTER COLUMN cl_init_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN cl_final_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN cl_init_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN cl_final_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN cl_blank_init TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN cl_blank_final TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN cl_molar TYPE numeric(20,8);
-- 1/2总碱
ALTER TABLE geo_water_corrosion_process ALTER COLUMN total_alkali_init_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN total_alkali_final_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN total_alkali_init_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN total_alkali_final_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN total_alkali_blank_init TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN total_alkali_blank_final TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN total_alkali_molar TYPE numeric(20,8);
-- 1/2Ca2+ 钙离子
ALTER TABLE geo_water_corrosion_process ALTER COLUMN ca_init_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN ca_final_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN ca_init_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN ca_final_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN ca_blank_init TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN ca_blank_final TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN ca_molar TYPE numeric(20,8);
-- 1/2Mg2+ 镁离子
ALTER TABLE geo_water_corrosion_process ALTER COLUMN mg_init_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN mg_final_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN mg_init_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN mg_final_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN mg_blank_init TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN mg_blank_final TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN mg_molar TYPE numeric(20,8);
-- 1/2SO42- 硫酸根
ALTER TABLE geo_water_corrosion_process ALTER COLUMN so4_init_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN so4_final_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN so4_init_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN so4_final_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN so4_blank_init TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN so4_blank_final TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN so4_molar TYPE numeric(20,8);
-- CO2侵蚀
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_corr_init_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_corr_final_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_corr_init_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_corr_final_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_corr_blank_init TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_corr_blank_final TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co2_corr_molar TYPE numeric(20,8);
-- OH- 氢氧根
ALTER TABLE geo_water_corrosion_process ALTER COLUMN oh_init_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN oh_final_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN oh_init_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN oh_final_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN oh_blank_init TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN oh_blank_final TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN oh_molar TYPE numeric(20,8);
-- 1/2CO32- 碳酸根
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co3_init_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co3_final_a TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co3_init_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co3_final_b TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co3_blank_init TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co3_blank_final TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN co3_molar TYPE numeric(20,8);
-- NH4+ 铵离子
ALTER TABLE geo_water_corrosion_process ALTER COLUMN nh4_absorbance TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN nh4_content TYPE numeric(20,8);
ALTER TABLE geo_water_corrosion_process ALTER COLUMN nh4_molar TYPE numeric(20,8);


-- ============================================================
-- 3. uk_project_rock_point_load_original (岩石点载荷试验数据表)
-- 原类型: numeric(10,2) / numeric(10,3)
-- ============================================================
ALTER TABLE uk_project_rock_point_load_original ALTER COLUMN failure_height TYPE numeric(20,8);
ALTER TABLE uk_project_rock_point_load_original ALTER COLUMN failure_width TYPE numeric(20,8);
ALTER TABLE uk_project_rock_point_load_original ALTER COLUMN mass TYPE numeric(20,8);
ALTER TABLE uk_project_rock_point_load_original ALTER COLUMN de TYPE numeric(20,8);
ALTER TABLE uk_project_rock_point_load_original ALTER COLUMN failure_load TYPE numeric(20,8);
ALTER TABLE uk_project_rock_point_load_original ALTER COLUMN uncorrected_strength TYPE numeric(20,8);
ALTER TABLE uk_project_rock_point_load_original ALTER COLUMN point_load_index TYPE numeric(20,8);
ALTER TABLE uk_project_rock_point_load_original ALTER COLUMN anisotropy_index TYPE numeric(20,8);
ALTER TABLE uk_project_rock_point_load_original ALTER COLUMN uniaxial_strength TYPE numeric(20,8);


-- ============================================================
-- 4. uk_project_rock_uniaxial_original (岩石单轴抗压试验数据表)
-- 原类型: numeric(10,2) / numeric(10,3)
-- ============================================================
-- 质量
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN mass_1 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN mass_2 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN mass_3 TYPE numeric(20,8);
-- 高度
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN height_1 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN height_2 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN height_3 TYPE numeric(20,8);
-- 直径
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN diameter_1 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN diameter_2 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN diameter_3 TYPE numeric(20,8);
-- 密度
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN natural_density TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN dried_density TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN saturated_density TYPE numeric(20,8);
-- 高径比
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN height_diameter_ratio_1 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN height_diameter_ratio_2 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN height_diameter_ratio_3 TYPE numeric(20,8);
-- 极限荷载
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN failure_load_1 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN failure_load_2 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN failure_load_3 TYPE numeric(20,8);
-- 天然抗压强度
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN natural_strength_1 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN natural_strength_2 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN natural_strength_3 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN natural_converted_strength_1 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN natural_converted_strength_2 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN natural_converted_strength_3 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN natural_avg_strength TYPE numeric(20,8);
-- 风干抗压强度
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN dried_strength_1 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN dried_strength_2 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN dried_strength_3 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN dried_converted_strength_1 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN dried_converted_strength_2 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN dried_converted_strength_3 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN dried_avg_strength TYPE numeric(20,8);
-- 饱和抗压强度
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN saturated_strength_1 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN saturated_strength_2 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN saturated_strength_3 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN saturated_converted_strength_1 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN saturated_converted_strength_2 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN saturated_converted_strength_3 TYPE numeric(20,8);
ALTER TABLE uk_project_rock_uniaxial_original ALTER COLUMN saturated_avg_strength TYPE numeric(20,8);


-- ============================================================
-- 5. uk_project_soil_test_geo_original (土工试验数据表)
-- 原类型: numeric(10,1) / numeric(10,2) / numeric(10,3) / numeric(4,2)
-- ============================================================
-- 物理性质
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN water_content TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN specific_gravity TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN natural_density TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN dry_density TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN saturation TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN void_ratio TYPE numeric(20,8);
-- 界限含水率
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN liquid_limit TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN plastic_limit TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN plasticity_index TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN liquidity_index TYPE numeric(20,8);
-- 剪切试验
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN cohesion_c TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN internal_friction_angle TYPE numeric(20,8);
-- 压缩试验
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN compression_modulus_es12 TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN compressibility_coeff_a12 TYPE numeric(20,8);
-- 高压固结
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN pre_consolidation_pressure TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN compression_index_cc TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN swelling_index_cs TYPE numeric(20,8);
-- 颗粒分析
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN particle_gravel TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN particle_sand_coarse TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN particle_sand_medium TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN particle_sand_fine TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN particle_silt TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN particle_clay TYPE numeric(20,8);
-- 化学分析
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN organic_content TYPE numeric(20,8);
ALTER TABLE uk_project_soil_test_geo_original ALTER COLUMN ph_value TYPE numeric(20,8);
