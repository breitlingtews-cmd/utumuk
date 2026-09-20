-- MDB成果数据页面库表及菜单

CREATE TABLE IF NOT EXISTS uk_mdb_result_file (
  id                 VARCHAR(36) PRIMARY KEY,
  project_id         VARCHAR(36) NOT NULL,
  original_file_name VARCHAR(255) NOT NULL,
  stored_file_name   VARCHAR(255),
  file_path          VARCHAR(500) NOT NULL,
  file_size          BIGINT,
  borehole_count     INTEGER DEFAULT 0,
  table_summary      TEXT,
  parsed_content     TEXT,
  is_latest          SMALLINT DEFAULT 0,
  remark             VARCHAR(500),
  create_by          VARCHAR(64),
  create_time        TIMESTAMP,
  update_by          VARCHAR(64),
  update_time        TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_uk_mdb_result_file_project
  ON uk_mdb_result_file (project_id);

CREATE INDEX IF NOT EXISTS idx_uk_mdb_result_file_project_latest
  ON uk_mdb_result_file (project_id, is_latest, create_time DESC);

COMMENT ON TABLE uk_mdb_result_file IS 'MDB成果文件记录';
COMMENT ON COLUMN uk_mdb_result_file.id IS '主键';
COMMENT ON COLUMN uk_mdb_result_file.project_id IS '项目ID';
COMMENT ON COLUMN uk_mdb_result_file.original_file_name IS '原始文件名';
COMMENT ON COLUMN uk_mdb_result_file.stored_file_name IS '存储文件名';
COMMENT ON COLUMN uk_mdb_result_file.file_path IS '文件路径';
COMMENT ON COLUMN uk_mdb_result_file.file_size IS '文件大小';
COMMENT ON COLUMN uk_mdb_result_file.borehole_count IS '钻孔数量';
COMMENT ON COLUMN uk_mdb_result_file.table_summary IS 'MDB表统计JSON';
COMMENT ON COLUMN uk_mdb_result_file.parsed_content IS 'MDB解析内容JSON';
COMMENT ON COLUMN uk_mdb_result_file.is_latest IS '是否当前项目最新版本';
COMMENT ON COLUMN uk_mdb_result_file.remark IS '备注';
COMMENT ON COLUMN uk_mdb_result_file.create_by IS '创建人';
COMMENT ON COLUMN uk_mdb_result_file.create_time IS '创建时间';
COMMENT ON COLUMN uk_mdb_result_file.update_by IS '更新人';
COMMENT ON COLUMN uk_mdb_result_file.update_time IS '更新时间';

DO $$
DECLARE
  inside_parent_id BIGINT;
  result_menu_id BIGINT;
BEGIN
  SELECT menu_id
  INTO inside_parent_id
  FROM public.sys_menu
  WHERE menu_name = '内业阶段'
    AND parent_id = 0
  ORDER BY menu_id
  LIMIT 1;

  IF inside_parent_id IS NULL THEN
    inside_parent_id := 2037;
  END IF;

  SELECT menu_id
  INTO result_menu_id
  FROM public.sys_menu
  WHERE component = 'project/inside/mdbresult/index'
     OR path = 'mdbresult'
     OR perms = 'inside:mdbresult:list'
     OR (menu_name IN ('成果数据', 'MDB成果数据') AND parent_id = inside_parent_id)
  ORDER BY menu_id
  LIMIT 1;

  IF result_menu_id IS NULL THEN
    INSERT INTO public.sys_menu (
      menu_name, parent_id, order_num, path, component, query, is_frame, is_cache,
      menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, use_type
    )
    VALUES (
      '成果数据', inside_parent_id, 5, 'mdbresult', 'project/inside/mdbresult/index', NULL, '1', '0',
      'C', '0', '0', 'inside:mdbresult:list', NULL, 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 'MDB成果数据页面', 'P'
    )
    RETURNING menu_id INTO result_menu_id;
  ELSE
    UPDATE public.sys_menu
    SET menu_name = '成果数据',
        parent_id = inside_parent_id,
        order_num = 5,
        path = 'mdbresult',
        component = 'project/inside/mdbresult/index',
        is_frame = '1',
        is_cache = '0',
        menu_type = 'C',
        visible = '0',
        status = '0',
        perms = 'inside:mdbresult:list',
        use_type = 'P',
        update_by = 'admin',
        update_time = CURRENT_TIMESTAMP,
        remark = 'MDB成果数据页面'
    WHERE menu_id = result_menu_id;
  END IF;

  IF EXISTS (SELECT 1 FROM public.sys_menu WHERE perms = 'inside:mdbresult:upload') THEN
    UPDATE public.sys_menu
    SET menu_name = '上传MDB成果',
        parent_id = result_menu_id,
        order_num = 1,
        menu_type = 'F',
        visible = '0',
        status = '0',
        perms = 'inside:mdbresult:upload',
        use_type = 'P',
        update_by = 'admin',
        update_time = CURRENT_TIMESTAMP,
        remark = '上传MDB成果'
    WHERE perms = 'inside:mdbresult:upload';
  ELSE
    INSERT INTO public.sys_menu (
      menu_name, parent_id, order_num, path, component, query, is_frame, is_cache,
      menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, use_type
    )
    VALUES (
      '上传MDB成果', result_menu_id, 1, NULL, NULL, NULL, '1', '0',
      'F', '0', '0', 'inside:mdbresult:upload', NULL, 'admin', CURRENT_TIMESTAMP, NULL, NULL, '上传MDB成果', 'P'
    );
  END IF;

  IF EXISTS (SELECT 1 FROM public.sys_menu WHERE perms = 'inside:mdbresult:query') THEN
    UPDATE public.sys_menu
    SET menu_name = '查询MDB成果',
        parent_id = result_menu_id,
        order_num = 2,
        menu_type = 'F',
        visible = '0',
        status = '0',
        perms = 'inside:mdbresult:query',
        use_type = 'P',
        update_by = 'admin',
        update_time = CURRENT_TIMESTAMP,
        remark = '查询MDB成果'
    WHERE perms = 'inside:mdbresult:query';
  ELSE
    INSERT INTO public.sys_menu (
      menu_name, parent_id, order_num, path, component, query, is_frame, is_cache,
      menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, use_type
    )
    VALUES (
      '查询MDB成果', result_menu_id, 2, NULL, NULL, NULL, '1', '0',
      'F', '0', '0', 'inside:mdbresult:query', NULL, 'admin', CURRENT_TIMESTAMP, NULL, NULL, '查询MDB成果', 'P'
    );
  END IF;
END $$;
