-- 成果表表头配置支持水腐蚀性、土中易溶盐按样品配置
ALTER TABLE "public"."geo_report_header_config"
  ADD COLUMN IF NOT EXISTS "sample_id" varchar(32),
  ADD COLUMN IF NOT EXISTS "submit_date" varchar(20),
  ADD COLUMN IF NOT EXISTS "test_date" varchar(20),
  ADD COLUMN IF NOT EXISTS "sample_number" varchar(255),
  ADD COLUMN IF NOT EXISTS "borehole_code" varchar(255),
  ADD COLUMN IF NOT EXISTS "sample_source" varchar(255),
  ADD COLUMN IF NOT EXISTS "sample_depth" varchar(100);

ALTER TABLE "public"."geo_report_header_config"
  DROP CONSTRAINT IF EXISTS "uk_geo_report_header_config_project_business";

CREATE UNIQUE INDEX IF NOT EXISTS "uk_geo_report_header_config_project_business"
  ON "public"."geo_report_header_config" ("project_id", "business_type")
  WHERE "sample_id" IS NULL OR "sample_id" = '';

CREATE UNIQUE INDEX IF NOT EXISTS "uk_geo_report_header_config_sample_business"
  ON "public"."geo_report_header_config" ("sample_id", "business_type")
  WHERE "sample_id" IS NOT NULL AND "sample_id" <> '';

COMMENT ON COLUMN "public"."geo_report_header_config"."sample_id" IS '样品ID（水腐蚀性、土中易溶盐按样品配置）';
COMMENT ON COLUMN "public"."geo_report_header_config"."business_type" IS '业务类型：1=岩土试验，2=岩石单轴，3=岩石点荷载，4=水腐蚀性，5=土中易溶盐';
COMMENT ON COLUMN "public"."geo_report_header_config"."submit_date" IS '送样日期';
COMMENT ON COLUMN "public"."geo_report_header_config"."test_date" IS '试验日期';
COMMENT ON COLUMN "public"."geo_report_header_config"."sample_number" IS '试样编号';
COMMENT ON COLUMN "public"."geo_report_header_config"."borehole_code" IS '钻孔编号';
COMMENT ON COLUMN "public"."geo_report_header_config"."sample_source" IS '样品来源（水样来源）';
COMMENT ON COLUMN "public"."geo_report_header_config"."sample_depth" IS '样品深度（水样深度/土样深度）';
