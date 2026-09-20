-- 土工试验-Web端溶液管理菜单及操作权限
DO $$
DECLARE
    soiltest_menu_id bigint;
    solution_menu_id bigint;
    process_menu_id bigint;
    permission_id bigint;
    permission_order integer := 1;
    permission_name text;
    permission_code text;
BEGIN
    SELECT menu_id INTO soiltest_menu_id
    FROM public.sys_menu
    WHERE menu_name = '土工试验' AND menu_type = 'M'
    ORDER BY menu_id
    LIMIT 1;

    IF soiltest_menu_id IS NULL THEN
        RAISE EXCEPTION '未找到土工试验父菜单';
    END IF;

    SELECT menu_id INTO process_menu_id
    FROM public.sys_menu
    WHERE parent_id = soiltest_menu_id AND path = 'processdata'
    ORDER BY menu_id
    LIMIT 1;

    SELECT menu_id INTO solution_menu_id
    FROM public.sys_menu
    WHERE parent_id = soiltest_menu_id AND path = 'solutionrecord'
    ORDER BY menu_id
    LIMIT 1;

    IF solution_menu_id IS NULL THEN
        INSERT INTO public.sys_menu (
            menu_name, parent_id, order_num, path, component, query,
            is_frame, is_cache, menu_type, visible, status, perms, icon,
            create_by, create_time, update_by, update_time, remark, use_type
        ) VALUES (
            '溶液管理', soiltest_menu_id, 5, 'solutionrecord',
            'project/soiltest/solutionrecord/index', NULL,
            '1', '0', 'C', '0', '0', 'soiltest:solution-record:list', NULL,
            'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP,
            '标准溶液标定及溶液配制记录', 'P'
        ) RETURNING menu_id INTO solution_menu_id;
    ELSE
        UPDATE public.sys_menu
        SET menu_name = '溶液管理', order_num = 5,
            component = 'project/soiltest/solutionrecord/index',
            perms = 'soiltest:solution-record:list', icon = NULL,
            visible = '0', status = '0', update_by = 'admin',
            update_time = CURRENT_TIMESTAMP,
            remark = '标准溶液标定及溶液配制记录'
        WHERE menu_id = solution_menu_id;
    END IF;

    FOR permission_name, permission_code IN
        SELECT * FROM (VALUES
            ('新增标定记录', 'soiltest:solution-calibration:add'),
            ('编辑标定记录', 'soiltest:solution-calibration:edit'),
            ('完成标定记录', 'soiltest:solution-calibration:complete'),
            ('重新编辑标定记录', 'soiltest:solution-calibration:reopen'),
            ('作废标定记录', 'soiltest:solution-calibration:void'),
            ('恢复标定记录', 'soiltest:solution-calibration:restore'),
            ('导出标定记录', 'soiltest:solution-calibration:export'),
            ('删除标定记录', 'soiltest:solution-calibration:remove'),
            ('新增配制记录', 'soiltest:solution-preparation:add'),
            ('编辑配制记录', 'soiltest:solution-preparation:edit'),
            ('导出配制记录', 'soiltest:solution-preparation:export'),
            ('删除配制记录', 'soiltest:solution-preparation:remove')
        ) AS permission_rows(name, code)
    LOOP
        SELECT menu_id INTO permission_id
        FROM public.sys_menu
        WHERE parent_id = solution_menu_id AND perms = permission_code
        ORDER BY menu_id
        LIMIT 1;

        IF permission_id IS NULL THEN
            INSERT INTO public.sys_menu (
                menu_name, parent_id, order_num, path, component, query,
                is_frame, is_cache, menu_type, visible, status, perms, icon,
                create_by, create_time, update_by, update_time, remark, use_type
            ) VALUES (
                permission_name, solution_menu_id, permission_order,
                NULL, NULL, NULL, '1', '0', 'F', '0', '0', permission_code, NULL,
                'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP,
                permission_name, 'P'
            ) RETURNING menu_id INTO permission_id;
        ELSE
            UPDATE public.sys_menu
            SET menu_name = permission_name, order_num = permission_order,
                visible = '0', status = '0', update_by = 'admin',
                update_time = CURRENT_TIMESTAMP
            WHERE menu_id = permission_id;
        END IF;
        permission_order := permission_order + 1;
    END LOOP;

    -- 已有“过程数据”权限的角色同步获得溶液管理及全部操作权限。
    INSERT INTO public.sys_role_menu (role_id, menu_id)
    SELECT DISTINCT source_roles.role_id, target_menus.menu_id
    FROM (
        SELECT role_id FROM public.sys_role_menu
        WHERE menu_id = COALESCE(process_menu_id, soiltest_menu_id)
    ) source_roles
    CROSS JOIN (
        SELECT menu_id FROM public.sys_menu
        WHERE menu_id = solution_menu_id OR parent_id = solution_menu_id
    ) target_menus
    WHERE NOT EXISTS (
        SELECT 1 FROM public.sys_role_menu existing
        WHERE existing.role_id = source_roles.role_id
          AND existing.menu_id = target_menus.menu_id
    );
END $$;
