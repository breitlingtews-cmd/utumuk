-- ----------------------------
-- 成果审批流程表字段扩展
-- 创建时间: 2026-02-03
-- 说明: 修改第二、第三节点审批规则，第二节点需要项目负责人和审定角色双人审批
--       增加退回逻辑，支持从状态2/3退回到状态1后的智能流转
-- ----------------------------

-- 新增审定角色确认人ID
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS authorize_id int8 DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.authorize_id IS '审定角色确认人ID';

-- 新增审定角色确认时间
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS authorize_time timestamp DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.authorize_time IS '审定角色确认时间';

-- 新增退回来源状态字段（用于支持退回后的跳转逻辑）
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS return_from_status int4 DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.return_from_status IS '退回来源状态（记录从哪个节点退回，用于智能跳转：2=从状态2退回，3=从状态3退回）';

-- 更新现有字段注释，明确用途
COMMENT ON COLUMN geo_result_approval.reviewer_id IS '项目负责人审批ID（第一或第二负责人）';
COMMENT ON COLUMN geo_result_approval.approver_id IS '批准角色审批ID';
