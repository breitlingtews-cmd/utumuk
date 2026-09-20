-- Add remove permission for MDB result sync batches.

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

  IF result_menu_id IS NULL THEN
    RETURN;
  END IF;

  IF EXISTS (SELECT 1 FROM public.sys_menu WHERE perms = 'inside:mdbresult:remove') THEN
    UPDATE public.sys_menu
    SET menu_name = '删除成果批次',
        parent_id = result_menu_id,
        order_num = 4,
        menu_type = 'F',
        visible = '0',
        status = '0',
        use_type = 'P',
        update_by = 'admin',
        update_time = CURRENT_TIMESTAMP,
        remark = '删除后台成果数据同步批次'
    WHERE perms = 'inside:mdbresult:remove';
  ELSE
    INSERT INTO public.sys_menu (
      menu_name, parent_id, order_num, path, component, query, is_frame, is_cache,
      menu_type, visible, status, perms, icon, create_by, create_time, update_by,
      update_time, remark, use_type
    ) VALUES (
      '删除成果批次', result_menu_id, 4, NULL, NULL, NULL, '1', '0',
      'F', '0', '0', 'inside:mdbresult:remove', NULL, 'admin', CURRENT_TIMESTAMP,
      NULL, NULL, '删除后台成果数据同步批次', 'P'
    );
  END IF;
END $$;
