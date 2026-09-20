ALTER TABLE "public"."geo_report_header_config"
  ADD COLUMN IF NOT EXISTS "instrument_checked" boolean DEFAULT true;

COMMENT ON COLUMN "public"."geo_report_header_config"."instrument_checked"
  IS '岩石点荷载原始记录是否勾选仪器设备，默认勾选';
