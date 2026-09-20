-- 成果审批：新增现场/专业负责人审批节点字段
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS responsible_leader_id int8 DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.responsible_leader_id IS '现场/专业负责人审批人ID（优先现场负责人，否则专业负责人）';

ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS responsible_leader_type varchar(20) DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.responsible_leader_type IS '负责人审批类型：site=现场负责人，specialty=专业负责人';

ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS responsible_leader_time timestamp DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.responsible_leader_time IS '现场/专业负责人审批时间';
