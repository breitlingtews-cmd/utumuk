-- =====================================================
-- 成果审批流程表 (完整版)
-- 表名: geo_result_approval
-- 整合来源: 20260113(建表)、20260129(add_tester_checker)、20260203(add_authorize_fields)
-- 整合时间: 2026-02-12
-- =====================================================

DROP TABLE IF EXISTS geo_result_approval;
CREATE TABLE geo_result_approval (
  id varchar(32) NOT NULL,
  project_id varchar(32) DEFAULT NULL,
  business_type smallint DEFAULT NULL,
  business_id varchar(32) DEFAULT NULL,
  generate_type smallint DEFAULT NULL,
  audit_status smallint DEFAULT 0,
  -- 提交人
  submitter_id int8 DEFAULT NULL,
  submit_time timestamp DEFAULT NULL,
  -- 试验确认人 (20260129新增)
  tester_id int8 DEFAULT NULL,
  tester_time timestamp DEFAULT NULL,
  -- 校对确认人 (20260129新增)
  checker_id int8 DEFAULT NULL,
  checker_time timestamp DEFAULT NULL,
  -- 项目负责人审批 (reviewer_id注释20260203更新)
  reviewer_id int8 DEFAULT NULL,
  reviewer_time timestamp DEFAULT NULL,
  -- 审定角色确认人 (20260203新增)
  authorize_id int8 DEFAULT NULL,
  authorize_time timestamp DEFAULT NULL,
  -- 批准角色审批 (approver_id注释20260203更新)
  approver_id int8 DEFAULT NULL,
  approver_time timestamp DEFAULT NULL,
  -- 审核人
  auditor_id int8 DEFAULT NULL,
  auditor_time timestamp DEFAULT NULL,
  -- 审核相关
  audit_time timestamp DEFAULT NULL,
  result_file_path varchar(500) DEFAULT NULL,
  -- 退回来源状态 (20260203新增)
  return_from_status int4 DEFAULT NULL,
  remark varchar(500) DEFAULT NULL,
  -- 系统字段
  create_by varchar(64) DEFAULT NULL,
  create_time timestamp DEFAULT CURRENT_TIMESTAMP,
  update_by varchar(64) DEFAULT NULL,
  update_time timestamp DEFAULT NULL,
  del_flag char(1) DEFAULT '0',
  PRIMARY KEY (id)
);

-- 创建索引
CREATE INDEX idx_result_approval_project_id ON geo_result_approval(project_id);
CREATE INDEX idx_result_approval_business_type ON geo_result_approval(business_type);
CREATE INDEX idx_result_approval_business_id ON geo_result_approval(business_id);
CREATE INDEX idx_result_approval_audit_status ON geo_result_approval(audit_status);

-- 添加表注释
COMMENT ON TABLE geo_result_approval IS '成果审批流程表';

-- 添加字段注释
COMMENT ON COLUMN geo_result_approval.id IS '主键ID(UUID)';
COMMENT ON COLUMN geo_result_approval.project_id IS '项目ID';
COMMENT ON COLUMN geo_result_approval.business_type IS '业务类型（1:岩土试验, 2:岩石单轴, 3:岩石点荷载, 4:水腐蚀性, 5:土可溶盐）';
COMMENT ON COLUMN geo_result_approval.business_id IS '业务ID';
COMMENT ON COLUMN geo_result_approval.generate_type IS '生成类型（0:自动生成, 1:手动上传）';
COMMENT ON COLUMN geo_result_approval.audit_status IS '审核状态（0:待提交, 1:已提交待审定, 2:已审定待批准, 3:已批准待审核, 4:已审核通过, 5:驳回）';
COMMENT ON COLUMN geo_result_approval.submitter_id IS '提交人ID';
COMMENT ON COLUMN geo_result_approval.submit_time IS '提交时间';
COMMENT ON COLUMN geo_result_approval.tester_id IS '试验确认人ID';
COMMENT ON COLUMN geo_result_approval.tester_time IS '试验确认时间';
COMMENT ON COLUMN geo_result_approval.checker_id IS '校对确认人ID';
COMMENT ON COLUMN geo_result_approval.checker_time IS '校对确认时间';
COMMENT ON COLUMN geo_result_approval.reviewer_id IS '项目负责人审批ID（第一或第二负责人）';
COMMENT ON COLUMN geo_result_approval.reviewer_time IS '审定时间（第一负责人）';
COMMENT ON COLUMN geo_result_approval.authorize_id IS '审定角色确认人ID';
COMMENT ON COLUMN geo_result_approval.authorize_time IS '审定角色确认时间';
COMMENT ON COLUMN geo_result_approval.approver_id IS '批准角色审批ID';
COMMENT ON COLUMN geo_result_approval.approver_time IS '批准时间（第二负责人）';
COMMENT ON COLUMN geo_result_approval.auditor_id IS '审核人ID';
COMMENT ON COLUMN geo_result_approval.auditor_time IS '审核确认时间';
COMMENT ON COLUMN geo_result_approval.audit_time IS '审核时间';
COMMENT ON COLUMN geo_result_approval.result_file_path IS '成果文件地址';
COMMENT ON COLUMN geo_result_approval.return_from_status IS '退回来源状态（记录从哪个节点退回，用于智能跳转：2=从状态2退回，3=从状态3退回）';
COMMENT ON COLUMN geo_result_approval.remark IS '备注';
COMMENT ON COLUMN geo_result_approval.create_by IS '创建者';
COMMENT ON COLUMN geo_result_approval.create_time IS '创建时间';
COMMENT ON COLUMN geo_result_approval.update_by IS '更新者';
COMMENT ON COLUMN geo_result_approval.update_time IS '更新时间';
COMMENT ON COLUMN geo_result_approval.del_flag IS '删除标志（0代表存在 1代表删除）';
