-- 已部署溶液管理菜单增量补充“恢复标定记录”权限。
DO $$
DECLARE
    solution_menu_id bigint;
    restore_menu_id bigint;
BEGIN
    SELECT menu_id INTO solution_menu_id
    FROM public.sys_menu
    WHERE path = 'solutionrecord'
      AND component = 'project/soiltest/solutionrecord/index'
    ORDER BY menu_id
    LIMIT 1;

    IF solution_menu_id IS NULL THEN
        RAISE EXCEPTION '未找到溶液管理菜单，请先执行01号菜单脚本';
    END IF;

    SELECT menu_id INTO restore_menu_id
    FROM public.sys_menu
    WHERE parent_id = solution_menu_id
      AND perms = 'soiltest:solution-calibration:restore'
    ORDER BY menu_id
    LIMIT 1;

    IF restore_menu_id IS NULL THEN
        INSERT INTO public.sys_menu (
            menu_name, parent_id, order_num, path, component, query,
            is_frame, is_cache, menu_type, visible, status, perms, icon,
            create_by, create_time, update_by, update_time, remark, use_type
        ) VALUES (
            '恢复标定记录', solution_menu_id, 6, NULL, NULL, NULL,
            '1', '0', 'F', '0', '0', 'soiltest:solution-calibration:restore', NULL,
            'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP,
            '恢复已作废的标准溶液标定记录', 'P'
        ) RETURNING menu_id INTO restore_menu_id;
    ELSE
        UPDATE public.sys_menu
        SET menu_name = '恢复标定记录', order_num = 6,
            visible = '0', status = '0', update_by = 'admin',
            update_time = CURRENT_TIMESTAMP,
            remark = '恢复已作废的标准溶液标定记录'
        WHERE menu_id = restore_menu_id;
    END IF;

    UPDATE public.sys_menu
    SET order_num = CASE perms
        WHEN 'soiltest:solution-calibration:add' THEN 1
        WHEN 'soiltest:solution-calibration:edit' THEN 2
        WHEN 'soiltest:solution-calibration:complete' THEN 3
        WHEN 'soiltest:solution-calibration:reopen' THEN 4
        WHEN 'soiltest:solution-calibration:void' THEN 5
        WHEN 'soiltest:solution-calibration:restore' THEN 6
        WHEN 'soiltest:solution-calibration:export' THEN 7
        WHEN 'soiltest:solution-calibration:remove' THEN 8
        WHEN 'soiltest:solution-preparation:add' THEN 9
        WHEN 'soiltest:solution-preparation:edit' THEN 10
        WHEN 'soiltest:solution-preparation:export' THEN 11
        WHEN 'soiltest:solution-preparation:remove' THEN 12
        ELSE order_num
    END,
        update_by = 'admin',
        update_time = CURRENT_TIMESTAMP
    WHERE parent_id = solution_menu_id
      AND perms IN (
          'soiltest:solution-calibration:add',
          'soiltest:solution-calibration:edit',
          'soiltest:solution-calibration:complete',
          'soiltest:solution-calibration:reopen',
          'soiltest:solution-calibration:void',
          'soiltest:solution-calibration:restore',
          'soiltest:solution-calibration:export',
          'soiltest:solution-calibration:remove',
          'soiltest:solution-preparation:add',
          'soiltest:solution-preparation:edit',
          'soiltest:solution-preparation:export',
          'soiltest:solution-preparation:remove'
      );

    INSERT INTO public.sys_role_menu (role_id, menu_id)
    SELECT role_menu.role_id, restore_menu_id
    FROM public.sys_role_menu role_menu
    WHERE role_menu.menu_id = solution_menu_id
      AND NOT EXISTS (
          SELECT 1
          FROM public.sys_role_menu existing
          WHERE existing.role_id = role_menu.role_id
            AND existing.menu_id = restore_menu_id
      );
END $$;
