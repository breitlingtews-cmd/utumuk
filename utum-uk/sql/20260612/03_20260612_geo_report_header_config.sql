-- 土工成果表表头配置
CREATE TABLE IF NOT EXISTS "public"."geo_report_header_config" (
  "id" varchar(32) NOT NULL,
  "project_id" varchar(32) NOT NULL,
  "sample_id" varchar(32),
  "business_type" varchar(20) NOT NULL DEFAULT '1',
  "entrusting_organization" varchar(255),
  "project_name" varchar(500),
  "test_number" varchar(255),
  "report_date" varchar(20),
  "submit_date" varchar(20),
  "test_date" varchar(20),
  "sample_number" varchar(255),
  "borehole_code" varchar(255),
  "sample_source" varchar(255),
  "sample_depth" varchar(100),
  "create_by" varchar(64),
  "create_time" timestamp(6) DEFAULT CURRENT_TIMESTAMP,
  "update_by" varchar(64),
  "update_time" timestamp(6) DEFAULT CURRENT_TIMESTAMP,
  "remark" varchar(500),
  CONSTRAINT "pk_geo_report_header_config" PRIMARY KEY ("id")
);

CREATE UNIQUE INDEX IF NOT EXISTS "uk_geo_report_header_config_project_business"
  ON "public"."geo_report_header_config" ("project_id", "business_type")
  WHERE "sample_id" IS NULL OR "sample_id" = '';

CREATE UNIQUE INDEX IF NOT EXISTS "uk_geo_report_header_config_sample_business"
  ON "public"."geo_report_header_config" ("sample_id", "business_type")
  WHERE "sample_id" IS NOT NULL AND "sample_id" <> '';

COMMENT ON TABLE "public"."geo_report_header_config" IS '成果表表头配置';
COMMENT ON COLUMN "public"."geo_report_header_config"."id" IS '主键ID';
COMMENT ON COLUMN "public"."geo_report_header_config"."project_id" IS '项目ID';
COMMENT ON COLUMN "public"."geo_report_header_config"."sample_id" IS '样品ID（水腐蚀性、土中易溶盐按样品配置）';
COMMENT ON COLUMN "public"."geo_report_header_config"."business_type" IS '业务类型：1=岩土试验，2=岩石单轴，3=岩石点荷载，4=水腐蚀性，5=土中易溶盐';
COMMENT ON COLUMN "public"."geo_report_header_config"."entrusting_organization" IS '委托单位';
COMMENT ON COLUMN "public"."geo_report_header_config"."project_name" IS '工程名称';
COMMENT ON COLUMN "public"."geo_report_header_config"."test_number" IS '试验编号';
COMMENT ON COLUMN "public"."geo_report_header_config"."report_date" IS '报告日期';
COMMENT ON COLUMN "public"."geo_report_header_config"."submit_date" IS '送样日期';
COMMENT ON COLUMN "public"."geo_report_header_config"."test_date" IS '试验日期';
COMMENT ON COLUMN "public"."geo_report_header_config"."sample_number" IS '试样编号';
COMMENT ON COLUMN "public"."geo_report_header_config"."borehole_code" IS '钻孔编号';
COMMENT ON COLUMN "public"."geo_report_header_config"."sample_source" IS '样品来源（水样来源）';
COMMENT ON COLUMN "public"."geo_report_header_config"."sample_depth" IS '样品深度（水样深度/土样深度）';
