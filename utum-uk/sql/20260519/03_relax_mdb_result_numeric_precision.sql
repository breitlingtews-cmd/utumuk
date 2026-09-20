-- 成果数据同步表数值字段精度放宽迁移脚本
-- 说明：uk_mdb_result 是理正原始成果同步镜像，字段值需要完整保存。
--       部分理正字段虽然表现为数值类型，但实际存放长编码或内部标识，
--       numeric(20,8) 会限制整数位数并导致上传失败，因此统一放宽为 numeric。

BEGIN;

DO $$
DECLARE
  col RECORD;
BEGIN
  FOR col IN
    SELECT table_name, column_name
    FROM information_schema.columns
    WHERE table_schema = 'uk_mdb_result'
      AND data_type = 'numeric'
      AND numeric_precision = 20
      AND numeric_scale = 8
  LOOP
    EXECUTE format(
      'ALTER TABLE uk_mdb_result.%I ALTER COLUMN %I TYPE NUMERIC',
      col.table_name,
      col.column_name
    );
  END LOOP;
END $$;

COMMIT;
