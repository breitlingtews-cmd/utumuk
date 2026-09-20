-- PostgreSQL。原始记录校核独立于 geo_result_approval，不修改试验数据和成果审批。
BEGIN;
CREATE TABLE IF NOT EXISTS geo_original_record_approval (
    id varchar(32) PRIMARY KEY,
    project_id varchar(64) NOT NULL,
    project_name varchar(500) NOT NULL,
    business_type varchar(8) NOT NULL CHECK (business_type IN ('3','4','5')),
    title varchar(200) NOT NULL,
    status varchar(20) NOT NULL CHECK (status IN ('GENERATING','PENDING','APPROVED','REJECTED','WITHDRAWN')),
    file_status varchar(20) NOT NULL CHECK (file_status IN ('QUEUED','RUNNING','READY','FAILED')),
    error_message varchar(1000),
    opinion varchar(1000),
    submitter_id bigint NOT NULL,
    submitter_name varchar(100) NOT NULL,
    reviewer_id bigint NOT NULL,
    reviewer_name varchar(100) NOT NULL,
    sample_count integer NOT NULL CHECK (sample_count > 0),
    version integer NOT NULL DEFAULT 1,
    previous_id varchar(32),
    request_key varchar(64) NOT NULL,
    export_options text,
    tester_sign_file varchar(1000),
    reviewer_sign_file varchar(1000),
    pending_file varchar(1000),
    final_file varchar(1000),
    job_token varchar(32),
    create_time timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_original_request UNIQUE(submitter_id,request_key)
);
CREATE INDEX IF NOT EXISTS idx_original_project ON geo_original_record_approval(project_id,business_type,status);
CREATE INDEX IF NOT EXISTS idx_original_reviewer ON geo_original_record_approval(reviewer_id,status);
COMMENT ON TABLE geo_original_record_approval IS '原始记录独立校核批次';
COMMENT ON COLUMN geo_original_record_approval.business_type IS '3点荷载/4水腐蚀性/5土易溶盐';

CREATE TABLE IF NOT EXISTS geo_original_record_approval_item (
    id varchar(32) PRIMARY KEY,
    approval_id varchar(32) NOT NULL REFERENCES geo_original_record_approval(id),
    sample_key varchar(200) NOT NULL,
    sample_no varchar(200),
    borehole_code varchar(200),
    sample_depth varchar(100),
    sort_order integer NOT NULL,
    data_hash varchar(64) NOT NULL,
    source_hash varchar(64) NOT NULL,
    snapshot_json text NOT NULL,
    source_file varchar(1000),
    CONSTRAINT uk_original_item UNIQUE(approval_id,sample_key)
);
CREATE INDEX IF NOT EXISTS idx_original_sample ON geo_original_record_approval_item(sample_key);
COMMENT ON TABLE geo_original_record_approval_item IS '原始记录样品及不可变数据快照';
COMMENT ON COLUMN geo_original_record_approval_item.source_hash IS '提交时Excel快照文件SHA256';

CREATE TABLE IF NOT EXISTS geo_original_record_approval_log (
    id varchar(32) PRIMARY KEY,
    approval_id varchar(32) NOT NULL REFERENCES geo_original_record_approval(id),
    action varchar(40) NOT NULL,
    user_id bigint,
    user_name varchar(100),
    opinion varchar(1000),
    create_time timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_original_log ON geo_original_record_approval_log(approval_id,create_time);
COMMENT ON TABLE geo_original_record_approval_log IS '原始记录校核操作记录';

-- 唯一匹配有效账号才初始化；未匹配/重名时保留空值，由管理员填写正确用户ID。
INSERT INTO sys_config(config_name,config_key,config_value,config_type,create_by,create_time,remark)
SELECT '原始记录固定校核人','soiltest.originalRecord.reviewerId',
    CASE WHEN count(*)=1 THEN min(user_id)::text ELSE '' END,'Y','admin',CURRENT_TIMESTAMP,
    '李丽敏对应的系统用户ID；不按姓名动态选人'
FROM sys_user WHERE nick_name='李丽敏' AND status='0' AND del_flag='0'
HAVING NOT EXISTS(SELECT 1 FROM sys_config WHERE config_key='soiltest.originalRecord.reviewerId');

DO $$
DECLARE
    process_menu_id bigint;
    permission_id bigint;
BEGIN
    SELECT menu_id INTO process_menu_id FROM sys_menu
    WHERE component='project/soiltest/processdata/index' OR (path='processdata' AND use_type='P')
    ORDER BY menu_id LIMIT 1;
    IF process_menu_id IS NULL THEN
        RAISE EXCEPTION '未找到过程数据菜单，请确认菜单配置';
    END IF;
    SELECT menu_id INTO permission_id FROM sys_menu WHERE perms='soiltest:originalApproval:access' ORDER BY menu_id LIMIT 1;
    IF permission_id IS NULL THEN
        INSERT INTO sys_menu(menu_name,parent_id,order_num,path,is_frame,is_cache,menu_type,visible,status,perms,create_by,create_time,use_type)
        VALUES('原始记录校核',process_menu_id,90,NULL,'1','0','F','0','0','soiltest:originalApproval:access','admin',CURRENT_TIMESTAMP,'P')
        RETURNING menu_id INTO permission_id;
    END IF;
    INSERT INTO sys_role_menu(role_id,menu_id)
    SELECT DISTINCT r.role_id,permission_id FROM sys_role r
    WHERE (r.role_key IN ('admin','rock_tester','water_tester','checker','verification')
        OR EXISTS(SELECT 1 FROM sys_role_menu pm WHERE pm.role_id=r.role_id AND pm.menu_id=process_menu_id))
      AND NOT EXISTS(SELECT 1 FROM sys_role_menu rm WHERE rm.role_id=r.role_id AND rm.menu_id=permission_id);
END $$;
COMMIT;
