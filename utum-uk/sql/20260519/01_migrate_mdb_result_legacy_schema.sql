-- MDB成果数据重构迁移脚本
-- 目标：删除旧的 MDB 文件上传解析存储表，取消“上传MDB成果”旧权限。
-- 新的成果数据表结构见 02_create_mdb_result_sync_schema.sql。

BEGIN;

DROP TABLE IF EXISTS public.uk_mdb_result_file CASCADE;

DO $$
DECLARE
  result_menu_id BIGINT;
BEGIN
  SELECT menu_id
  INTO result_menu_id
  FROM public.sys_menu
  WHERE component = 'project/inside/mdbresult/index'
     OR path = 'mdbresult'
     OR perms = 'inside:mdbresult:list'
  ORDER BY menu_id
  LIMIT 1;

  DELETE FROM public.sys_menu
  WHERE perms = 'inside:mdbresult:upload'
     OR menu_name IN ('上传MDB成果', '上传MDB成果文件');

  IF result_menu_id IS NOT NULL THEN
    UPDATE public.sys_menu
    SET menu_name = '成果数据',
        path = 'mdbresult',
        component = 'project/inside/mdbresult/index',
        perms = 'inside:mdbresult:list',
        remark = '成果数据同步页面',
        update_by = 'admin',
        update_time = CURRENT_TIMESTAMP
    WHERE menu_id = result_menu_id;
  END IF;
END $$;

COMMIT;
