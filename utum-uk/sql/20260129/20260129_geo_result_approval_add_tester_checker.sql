-- ----------------------------
-- 成果审批流程表字段扩展
-- 创建时间: 2026-01-29
-- 说明: 新增试验人和校对人字段，支持第一节点三个角色并行操作
-- ----------------------------

-- 新增试验确认人ID
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS tester_id int8 DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.tester_id IS '试验确认人ID';

-- 新增校对确认人ID  
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS checker_id int8 DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.checker_id IS '校对确认人ID';

-- 新增试验确认时间
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS tester_time timestamp DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.tester_time IS '试验确认时间';

-- 新增校对确认时间
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS checker_time timestamp DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.checker_time IS '校对确认时间';

-- 新增审核确认时间
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS auditor_time timestamp DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.auditor_time IS '审核确认时间';

-- 新增审定时间（第一负责人）
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS reviewer_time timestamp DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.reviewer_time IS '审定时间（第一负责人）';

-- 新增批准时间（第二负责人）
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS approver_time timestamp DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.approver_time IS '批准时间（第二负责人）';
