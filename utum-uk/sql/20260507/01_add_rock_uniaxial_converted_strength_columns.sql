-- 岩石单轴抗压原始记录表：补齐换算后单轴抗压强度及平均强度字段
-- 说明：新环境通常已存在这些字段；本脚本用于兼容旧环境，重复执行不会报错。

ALTER TABLE "uk_project_rock_uniaxial_original"
    ADD COLUMN IF NOT EXISTS "natural_converted_strength_1" numeric(20,8),
    ADD COLUMN IF NOT EXISTS "natural_converted_strength_2" numeric(20,8),
    ADD COLUMN IF NOT EXISTS "natural_converted_strength_3" numeric(20,8),
    ADD COLUMN IF NOT EXISTS "natural_avg_strength" numeric(20,8),
    ADD COLUMN IF NOT EXISTS "dried_converted_strength_1" numeric(20,8),
    ADD COLUMN IF NOT EXISTS "dried_converted_strength_2" numeric(20,8),
    ADD COLUMN IF NOT EXISTS "dried_converted_strength_3" numeric(20,8),
    ADD COLUMN IF NOT EXISTS "dried_avg_strength" numeric(20,8),
    ADD COLUMN IF NOT EXISTS "saturated_converted_strength_1" numeric(20,8),
    ADD COLUMN IF NOT EXISTS "saturated_converted_strength_2" numeric(20,8),
    ADD COLUMN IF NOT EXISTS "saturated_converted_strength_3" numeric(20,8),
    ADD COLUMN IF NOT EXISTS "saturated_avg_strength" numeric(20,8);

COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."natural_converted_strength_1" IS '天然换算后单轴抗压强度1(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."natural_converted_strength_2" IS '天然换算后单轴抗压强度2(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."natural_converted_strength_3" IS '天然换算后单轴抗压强度3(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."natural_avg_strength" IS '天然平均强度(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."dried_converted_strength_1" IS '风干换算后单轴抗压强度1(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."dried_converted_strength_2" IS '风干换算后单轴抗压强度2(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."dried_converted_strength_3" IS '风干换算后单轴抗压强度3(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."dried_avg_strength" IS '风干平均强度(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."saturated_converted_strength_1" IS '饱和换算后单轴抗压强度1(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."saturated_converted_strength_2" IS '饱和换算后单轴抗压强度2(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."saturated_converted_strength_3" IS '饱和换算后单轴抗压强度3(MPa)';
COMMENT ON COLUMN "uk_project_rock_uniaxial_original"."saturated_avg_strength" IS '饱和平均强度(MPa)';
