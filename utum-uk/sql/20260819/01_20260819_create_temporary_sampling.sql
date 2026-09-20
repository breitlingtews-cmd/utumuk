-- 水腐蚀、土易溶盐临时取样。
-- 临时取样转正式时沿用相同 ID 写入 zk_sampling，不自动创建委托或批次。
CREATE TABLE IF NOT EXISTS zk_temporary_sampling (
    id varchar(32) NOT NULL,
    project_id varchar(32) NOT NULL,
    source_business_type varchar(32),
    temporary_code varchar(60) NOT NULL,
    sampling_type varchar(60),
    borehole_id varchar(32),
    borehole_hint varchar(100),
    sampling_code varchar(60),
    top_depth numeric(24,2),
    bottom_depth numeric(24,2),
    soil_sample_type varchar(60),
    water_sample_type varchar(60),
    stratum_name varchar(255),
    description varchar(500),
    sample_rq_code varchar(60),
    sampling_tool varchar(60),
    image_url text,
    status varchar(20) NOT NULL DEFAULT 'PENDING',
    version integer NOT NULL DEFAULT 0,
    converted_by varchar(64),
    converted_time timestamp(6),
    create_by varchar(64),
    create_time timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_by varchar(64),
    update_time timestamp(6),
    remark varchar(500),
    del_flag char(1) NOT NULL DEFAULT '0',
    CONSTRAINT zk_temporary_sampling_pkey PRIMARY KEY (id),
    CONSTRAINT uk_temporary_sampling_project_code UNIQUE (project_id, temporary_code)
);

CREATE INDEX IF NOT EXISTS idx_temporary_sampling_project_status
    ON zk_temporary_sampling(project_id, status, del_flag);
CREATE INDEX IF NOT EXISTS idx_temporary_sampling_borehole
    ON zk_temporary_sampling(borehole_id);

COMMENT ON TABLE zk_temporary_sampling IS '水腐蚀、土易溶盐临时取样';
COMMENT ON COLUMN zk_temporary_sampling.source_business_type IS '创建入口：WATER_CORROSION/SOIL_SOLUBLE_SALT';
COMMENT ON COLUMN zk_temporary_sampling.temporary_code IS '临时编号，项目内唯一';
COMMENT ON COLUMN zk_temporary_sampling.borehole_hint IS '钻孔未确认时手动录入的孔号或说明';
COMMENT ON COLUMN zk_temporary_sampling.status IS 'PENDING待转正式、CONVERTED已转正式、VOIDED已作废';
COMMENT ON COLUMN zk_temporary_sampling.version IS '乐观锁版本号';
